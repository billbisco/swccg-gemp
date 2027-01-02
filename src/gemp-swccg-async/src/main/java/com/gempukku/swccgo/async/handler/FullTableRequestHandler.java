package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.chat.ChatServer;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.guest.GuestSeatPlayer;
import com.gempukku.swccgo.sabacc.full.FullTable;
import com.gempukku.swccgo.sabacc.full.FullTableRecords;
import com.gempukku.swccgo.sabacc.full.FullTables;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Sabacc for up to eight people at one table (#91).
 * <ul>
 *   <li>GET /fullTable: the open tables with room, for everybody</li>
 *   <li>POST /fullTable/open: house, open (true: listed for everybody), gamblers (how many of the house's sit down too); answers {code}</li>
 *   <li>GET /fullTable/{code}: the table as this person sees it; for somebody who does not sit there only who does</li>
 *   <li>GET /fullTable/{code}/faces: the faces to choose from, and which of them somebody else at the table has</li>
 *   <li>GET /fullTable/replay/{id}?view=: the replay of a table that is over, as this player saw it, or as anybody may
 *   (FullTableRecords.replay). Whoever has the link may look, as at every other replay.</li>
 *   <li>POST /fullTable/{code}/sit, /leave, /bet (amount), /draw (another: true or false), /buyBack, /face (id), /gambler (come:
 *   true or false; the host only): answers the table as it is then</li>
 * </ul>
 * All but looking needs an account. The chat is the room "Sabacc {code}".
 */
public class FullTableRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final ChatServer _chatServer;
    private final FullTables _tables;
    private final FullTableRecords _records;
    /** Makes the replays of tables that are over, so that nobody waits for it. */
    private final ExecutorService _later = Executors.newSingleThreadExecutor(work -> {
        Thread thread = new Thread(work, "sabacc-replays");
        thread.setDaemon(true);
        return thread;
    });

    public FullTableRequestHandler(Map<Type, Object> context) {
        super(context);
        _chatServer = extractObject(context, ChatServer.class);
        GameRecorder recorder = (GameRecorder) context.get(GameRecorder.class);
        _records = recorder == null ? null : recorder.fullTables();
        _tables = new FullTables(System::currentTimeMillis, this::closed, _records);
        for (FullTable table : _tables.all())
            openChat(table);
    }

    private void closed(FullTable table) {
        _chatServer.destroyChatRoom(room(table.code()));
        long now = System.currentTimeMillis();
        if (_records != null)
            _later.execute(() -> _records.closed(table, now));
    }

    private void openChat(FullTable table) {
        _chatServer.createChatRoom(room(table.code()), true, 120, null, true, false);
    }

    private static String room(String code) {
        return "Sabacc " + code;
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        boolean post = request.method() == HttpMethod.POST;
        if (!post && (uri.isEmpty() || uri.equals("/"))) {
            List<Object> rows = new ArrayList<>();
            for (FullTable table : _tables.waiting())
                rows.add(row(table));
            json(responseWriter, Map.of("tables", rows));
            return;
        }
        String[] parts = uri.substring(1).split("/");
        if (!post && parts.length == 2 && "replay".equals(parts[0])) {
            Object replay = _records == null ? null : _records.replay(parts[1], getQueryParameterSafely(new QueryStringDecoder(request.uri()), "view"));
            if (replay == null)
                throw new HttpProcessingException(404);
            json(responseWriter, replay);
            return;
        }
        if (!post) {
            if (_tables.find(parts[0]) == null && _records != null && _records.isStopped(parts[0].toUpperCase(Locale.ROOT))) {
                json(responseWriter, Map.of("stopped", FullTableRecords.CANT_GO_ON));
                return;
            }
            FullTable table = need(parts[0]);
            Player viewer = visitorOrPlayer(request, null);
            if (parts.length == 2 && "faces".equals(parts[1])) {
                json(responseWriter, Map.of("faces", table.faces(viewer != null ? viewer.getName() : null)));
                return;
            }
            if (parts.length != 1)
                throw new HttpProcessingException(404);
            if (viewer == null || GuestSeatPlayer.isGuest(viewer))
                json(responseWriter, row(table));
            else {
                Map<String, Object> view = table.view(viewer.getName(), System.currentTimeMillis());
                if (view.get("me") == null) {
                    Map<String, Object> row = row(table);
                    row.put("viewer", viewer.getName());
                    json(responseWriter, row);
                } else
                    json(responseWriter, view);
            }
            return;
        }
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            Player player = getResourceOwnerSafely(request, null);
            String name = player.getName();
            if (parts.length == 1 && "open".equals(parts[0])) {
                FullTable table = _tables.open(name, getFormParameterSafely(form, "house"), "true".equals(getFormParameterSafely(form, "open")), number(getFormParameterSafely(form, "gamblers")));
                if (table == null)
                    throw new HttpProcessingException(400);
                openChat(table);
                minigameStarted(request, player, remoteIp, "sabacc", table.code());
                json(responseWriter, Map.of("code", table.code()));
                return;
            }
            if (parts.length != 2)
                throw new HttpProcessingException(404);
            FullTable table = need(parts[0]);
            long now = System.currentTimeMillis();
            table.tick(now);
            switch (parts[1]) {
                case "sit" -> {
                    boolean knew = table.view(name, now).get("me") != null;
                    if (table.sit(name, now) == null) {
                        json(responseWriter, Map.of("error", "Every seat is taken."));
                        return;
                    }
                    if (!knew)
                        minigameStarted(request, player, remoteIp, "sabacc", table.code());
                }
                case "leave" -> {
                    table.leave(name, now);
                    json(responseWriter, Map.of("left", true));
                    return;
                }
                case "bet" -> table.bet(name, number(getFormParameterSafely(form, "amount")), now);
                case "draw" -> table.draw(name, "true".equals(getFormParameterSafely(form, "another")), now);
                case "buyBack" -> table.buyBack(name, now);
                case "face" -> table.chooseFace(name, getFormParameterSafely(form, "id"));
                case "gambler" -> table.gambler(name, "true".equals(getFormParameterSafely(form, "come")), now);
                default -> throw new HttpProcessingException(404);
            }
            json(responseWriter, table.view(name, now));
        } finally {
            form.destroy();
        }
    }

    private FullTable need(String code) throws HttpProcessingException {
        FullTable table = _tables.find(code);
        if (table == null)
            throw new HttpProcessingException(404);
        return table;
    }

    private static Map<String, Object> row(FullTable table) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("code", table.code());
        row.put("host", table.host());
        row.put("people", table.people());
        row.put("room", table.hasRoom());
        row.put("name", table.house().getVariant().getName() + " Sabacc");
        row.put("portrait", "images/sabacc/" + table.house().getArt());
        return row;
    }

    private static int number(String text) {
        try {
            return text == null ? 0 : Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static void json(ResponseWriter responseWriter, Object body) {
        responseWriter.writeJsonResponse(JSON.toJSONString(body, SerializerFeature.WriteMapNullValue, SerializerFeature.DisableCircularReferenceDetect));
    }
}
