package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.chat.ChatServer;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.state.SeatLook;
import com.gempukku.swccgo.guest.GuestSeatPlayer;
import com.gempukku.swccgo.looks.Looks;
import com.gempukku.swccgo.podrace.PodraceRacers;
import com.gempukku.swccgo.podrace.eight.RaceRecords;
import com.gempukku.swccgo.podrace.eight.RaceTable;
import com.gempukku.swccgo.podrace.eight.RaceTables;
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
 * Podracing for up to eight (#2021).
 * <ul>
 *   <li>GET /raceTable: the open races with a free seat, for everybody</li>
 *   <li>POST /raceTable/open: racer, longRace, open (true: listed for everybody), house (how many racers of the house line up too); answers {code}</li>
 *   <li>GET /raceTable/{code}?race=&since=: the race as this person sees it, with what happened after event "since" of the
 *   race that began at "race"; for somebody who is not in it only who is</li>
 *   <li>GET /raceTable/replay/{id}?view=: the replay of a race that is over, as this player saw it, or as anybody may</li>
 *   <li>POST /raceTable/{code}/sit, /leave, /racer (id), /long (on), /house (come), /start, /pit (leg, option, target), /again:
 *   answers the race as it is then</li>
 * </ul>
 * All but looking needs an account. The chat is the room "Podrace {code}".
 */
public class RaceTableRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final ChatServer _chatServer;
    private final RaceTables _tables;
    private final RaceRecords _records;
    private final Looks _looks;
    /** Makes the replays of races that are over, so that nobody waits for it. */
    private final ExecutorService _later = Executors.newSingleThreadExecutor(work -> {
        Thread thread = new Thread(work, "podrace-replays");
        thread.setDaemon(true);
        return thread;
    });

    public RaceTableRequestHandler(Map<Type, Object> context) {
        super(context);
        _chatServer = extractObject(context, ChatServer.class);
        _looks = (Looks) context.get(Looks.class);
        GameRecorder recorder = (GameRecorder) context.get(GameRecorder.class);
        _records = recorder == null ? null : recorder.podraces();
        _tables = new RaceTables(System::currentTimeMillis, this::closed, _records);
        for (RaceTable table : _tables.all())
            openChat(table.code());
    }

    private void closed(RaceTable table) {
        // the next race at the same link keeps the chat
        if (_tables.isOn(table))
            _chatServer.destroyChatRoom(room(table.code()));
        long now = System.currentTimeMillis();
        if (_records != null)
            _later.execute(() -> _records.closed(table, now));
    }

    private void openChat(String code) {
        _chatServer.createChatRoom(room(code), true, 120, null, true, false);
    }

    private static String room(String code) {
        return "Podrace " + code;
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        boolean post = request.method() == HttpMethod.POST;
        if (!post && (uri.isEmpty() || uri.equals("/"))) {
            List<Object> rows = new ArrayList<>();
            for (RaceTable table : _tables.waiting())
                rows.add(row(table));
            json(responseWriter, Map.of("tables", rows));
            return;
        }
        String[] parts = uri.substring(1).split("/");
        QueryStringDecoder query = new QueryStringDecoder(request.uri());
        if (!post && parts.length == 2 && "replay".equals(parts[0])) {
            Object replay = _records == null ? null : _records.replay(parts[1], getQueryParameterSafely(query, "view"));
            if (replay == null)
                throw new HttpProcessingException(404);
            json(responseWriter, replay);
            return;
        }
        if (!post) {
            if (parts.length != 1)
                throw new HttpProcessingException(404);
            if (_tables.find(parts[0]) == null && _records != null && _records.isStopped(parts[0].toUpperCase(Locale.ROOT))) {
                json(responseWriter, Map.of("stopped", RaceRecords.CANT_GO_ON));
                return;
            }
            RaceTable table = need(parts[0]);
            Player viewer = visitorOrPlayer(request, null);
            if (viewer == null || GuestSeatPlayer.isGuest(viewer))
                json(responseWriter, row(table));
            else if (!table.isHere(viewer.getName())) {
                Map<String, Object> row = row(table);
                row.put("viewer", viewer.getName());
                json(responseWriter, row);
            } else {
                String race = getQueryParameterSafely(query, "race");
                if (!String.valueOf(table.race()).equals(race)) // the page is opened
                    paint(table, viewer.getName());
                json(responseWriter, view(table, viewer.getName(), race, getQueryParameterSafely(query, "since")));
            }
            return;
        }
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            Player player = getResourceOwnerSafely(request, null);
            String name = player.getName();
            if (parts.length == 1 && "open".equals(parts[0])) {
                String racer = getFormParameterSafely(form, "racer");
                if (PodraceRacers.get().byId(racer) == null)
                    throw new HttpProcessingException(400);
                RaceTable table = _tables.open(name, racer, "true".equals(getFormParameterSafely(form, "longRace")), "true".equals(getFormParameterSafely(form, "open")),
                        number(getFormParameterSafely(form, "house"), 7));
                openChat(table.code());
                minigameStarted(request, player, remoteIp, "podrace", table.code());
                json(responseWriter, Map.of("code", table.code()));
                return;
            }
            if (parts.length != 2)
                throw new HttpProcessingException(404);
            RaceTable table = need(parts[0]);
            long now = System.currentTimeMillis();
            table.tick(now);
            switch (parts[1]) {
                case "sit" -> {
                    if (!table.sit(name, now)) {
                        json(responseWriter, Map.of("error", "Every seat is taken."));
                        return;
                    }
                }
                case "leave" -> {
                    table.leave(name, now);
                    json(responseWriter, Map.of("left", true));
                    return;
                }
                case "racer" -> table.racer(name, getFormParameterSafely(form, "id"), now);
                case "long" -> table.length(name, "true".equals(getFormParameterSafely(form, "on")), now);
                case "house" -> table.house(name, "true".equals(getFormParameterSafely(form, "come")), now);
                case "start" -> table.start(name, now);
                case "pit" -> {
                    // a press that comes too late is not for the next leg
                    String target = getFormParameterSafely(form, "target");
                    if (number(getFormParameterSafely(form, "leg"), -1) == table.leg())
                        table.pit(name, number(getFormParameterSafely(form, "option"), -2), target == null || target.isEmpty() ? null : Integer.valueOf(number(target, -1)), now);
                }
                case "again" -> {
                    RaceTable next = _tables.again(table, name);
                    if (next != null)
                        table = next;
                }
                default -> throw new HttpProcessingException(404);
            }
            if (!table.isHere(name))
                json(responseWriter, row(table));
            else
                json(responseWriter, view(table, name, getFormParameterSafely(form, "race"), getFormParameterSafely(form, "since")));
        } finally {
            form.destroy();
        }
    }

    /** The paint that they bought goes on their Podracer (#2003). */
    private void paint(RaceTable table, String name) {
        SeatLook look = _looks == null ? null : _looks.atTable(name, null);
        table.paint(name, look == null ? "" : look.pod(), System.currentTimeMillis());
    }

    /** Only what the page does not have: all of another race than the one it shows. */
    private static Map<String, Object> view(RaceTable table, String name, String race, String since) {
        return table.view(name, String.valueOf(table.race()).equals(race) ? Math.max(0, number(since, 0)) : 0, System.currentTimeMillis());
    }

    private RaceTable need(String code) throws HttpProcessingException {
        RaceTable table = _tables.find(code);
        if (table == null)
            throw new HttpProcessingException(404);
        return table;
    }

    private static Map<String, Object> row(RaceTable table) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("code", table.code());
        row.put("host", table.host());
        row.put("people", table.people());
        row.put("room", table.hasRoom());
        row.put("racing", table.phase() != RaceTable.Phase.GRID);
        row.put("name", "Podrace");
        row.put("portrait", table.portrait());
        return row;
    }

    private static int number(String text, int otherwise) {
        try {
            return text == null ? otherwise : Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return otherwise;
        }
    }

    private static void json(ResponseWriter responseWriter, Object body) {
        responseWriter.writeJsonResponse(JSON.toJSONString(body, SerializerFeature.WriteMapNullValue, SerializerFeature.DisableCircularReferenceDetect));
    }
}
