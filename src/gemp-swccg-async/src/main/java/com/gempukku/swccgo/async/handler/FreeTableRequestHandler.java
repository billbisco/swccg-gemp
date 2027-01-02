package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.polling.LongPollableResource;
import com.gempukku.polling.LongPollingResource;
import com.gempukku.polling.LongPollingSystem;
import com.gempukku.polling.WaitingRequest;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.chat.ChatServer;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.freetable.CardKinds;
import com.gempukku.swccgo.freetable.FreeTable;
import com.gempukku.swccgo.freetable.FreeTables;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.state.SeatLook;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.looks.Looks;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The free table (#2017, docs/free-table.md): a table without rules for up to eight people.
 * <ul>
 *   <li>GET /freeTable: {mine: the tables where I have a seat, tables: the open ones with room}</li>
 *   <li>POST /freeTable/open: open (true: listed for everybody); answers {code}</li>
 *   <li>GET /freeTable/{code}?since=: the table as this person sees it. With "since" (the "at" of the answer before) it
 *   waits until there is news, and has only what is new. Who has no seat hears only who sits there, and with watch=true
 *   sees the table, if the host lets others watch.</li>
 *   <li>POST /freeTable/{code}/sit</li>
 *   <li>POST /freeTable/{code}/deck: deck (its name), library (true: a deck of the library)</li>
 *   <li>POST /freeTable/{code}/act: move (JSON, see FreeTable.act), since; answers the news, and "error" when it can't be done</li>
 * </ul>
 * All but looking needs an account. The chat is the room "Free table {code}".
 */
public class FreeTableRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private static final String VISITOR = "A visitor";
    private static final int LONGEST_MOVE = 20_000;
    private final ChatServer _chatServer;
    private final LongPollingSystem _polling;
    private final FreeTables _tables;
    private final Looks _looks;

    public FreeTableRequestHandler(Map<Type, Object> context, LongPollingSystem polling) {
        super(context);
        _chatServer = extractObject(context, ChatServer.class);
        _polling = polling;
        _looks = (Looks) context.get(Looks.class);
        GameRecorder recorder = (GameRecorder) context.get(GameRecorder.class);
        _tables = new FreeTables(CardKinds.from(extractObject(context, SwccgCardBlueprintLibrary.class)), System::currentTimeMillis, recorder == null ? null : recorder.freeTables(),
                code -> _chatServer.createChatRoom(room(code), true, 120, null, true, false), code -> _chatServer.destroyChatRoom(room(code)));
    }

    private static String room(String code) {
        return "Free table " + code;
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        String[] parts = uri.isEmpty() || uri.equals("/") ? new String[0] : uri.substring(1).split("/");
        if (request.method() == HttpMethod.POST)
            post(parts, request, responseWriter, remoteIp);
        else if (parts.length == 0)
            list(visitorOrPlayer(request, null), responseWriter);
        else if (parts.length == 1)
            look(need(parts[0]), request, responseWriter);
        else
            throw new HttpProcessingException(404);
    }

    private void list(Player player, ResponseWriter responseWriter) {
        List<Object> mine = new ArrayList<>(), open = new ArrayList<>();
        if (player != null)
            _tables.of(player.getName()).forEach((code, people) -> mine.add(Map.of("code", code, "people", people)));
        for (FreeTable table : _tables.waiting())
            open.add(row(table, null));
        json(responseWriter, Map.of("mine", mine, "tables", open));
    }

    private void look(FreeTable table, HttpRequest request, ResponseWriter responseWriter) {
        Player player = visitorOrPlayer(request, null);
        QueryStringDecoder query = new QueryStringDecoder(request.uri());
        String name = player == null ? VISITOR : player.getName(), since = getQueryParameterSafely(query, "since");
        if (!table.hasSeat(name) && !(table.watchersAllowed() && "true".equals(getQueryParameterSafely(query, "watch")))) {
            json(responseWriter, row(table, player));
            return;
        }
        if (since == null && _looks != null && table.hasSeat(name)) { // the page is opened: as at a game's start
            SeatLook light = _looks.atTable(name, Side.LIGHT), dark = _looks.atTable(name, Side.DARK);
            table.wears(name, light == null ? "" : light.back(), dark == null ? "" : dark.back(), light != null ? light.mat() : dark != null ? dark.mat() : "",
                    light != null ? light.shelf() : dark != null ? dark.shelf() : "");
        }
        if (since == null)
            json(responseWriter, table.view(name, null, System.currentTimeMillis()));
        else
            _polling.processLongPollingResource(new News(table, name, since, responseWriter), new LongPollableResource() {
                @Override
                public boolean registerRequest(WaitingRequest waiting) {
                    return table.waits(name, since, waiting);
                }

                @Override
                public void unregisterRequest(WaitingRequest waiting) {
                    table.waitsNoMore(waiting);
                }
            }, LongPollingSystem.QUIET_ROOM_WAIT_MS);
    }

    /** An answer that waits for something to tell. */
    private static final class News implements LongPollingResource {
        private final FreeTable _table;
        private final String _name, _since;
        private final ResponseWriter _writer;
        private boolean _written;

        private News(FreeTable table, String name, String since, ResponseWriter writer) {
            _table = table;
            _name = name;
            _since = since;
            _writer = writer;
        }

        @Override
        public synchronized boolean wasProcessed() {
            return _written;
        }

        @Override
        public synchronized void processIfNotProcessed() {
            if (_written)
                return;
            _written = true;
            if (_table.hasSeat(_name) || _table.watchersAllowed())
                json(_writer, _table.view(_name, _since, System.currentTimeMillis()));
            else
                json(_writer, Map.of("seat", false));
        }
    }

    private void post(String[] parts, HttpRequest request, ResponseWriter responseWriter, String remoteIp) throws Exception {
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            Player player = getResourceOwnerSafely(request, null);
            String name = player.getName();
            long now = System.currentTimeMillis();
            if (parts.length == 1 && "open".equals(parts[0])) {
                FreeTable table = _tables.open(name, "true".equals(getFormParameterSafely(form, "open")));
                if (table == null) {
                    json(responseWriter, Map.of("error", "You have a seat at ten tables. Get up from one of them first."));
                    return;
                }
                minigameStarted(request, player, remoteIp, "freetable", table.code());
                json(responseWriter, Map.of("code", table.code()));
                return;
            }
            if (parts.length != 2)
                throw new HttpProcessingException(404);
            FreeTable table = need(parts[0]);
            String error = switch (parts[1]) {
                case "sit" -> table.sit(name, now) ? null : "Every seat is taken.";
                case "deck" -> deck(table, player, getFormParameterSafely(form, "deck"), "true".equals(getFormParameterSafely(form, "library")), now);
                case "act" -> table.act(name, readMove(getFormParameterSafely(form, "move")), now);
                default -> throw new HttpProcessingException(404);
            };
            if (table.isEmpty()) {
                _tables.leftEmpty(table);
                json(responseWriter, Map.of("left", true));
                return;
            }
            String since = getFormParameterSafely(form, "since");
            JSONObject answer = "-".equals(since) ? new JSONObject() : table.hasSeat(name) ? table.view(name, since, now) : new JSONObject(Map.of("left", true));
            if (error != null)
                answer.put("error", error);
            json(responseWriter, answer);
        } finally {
            form.destroy();
        }
    }

    private static JSONObject readMove(String text) throws HttpProcessingException {
        try {
            JSONObject move = text == null || text.length() > LONGEST_MOVE ? null : JSON.parseObject(text);
            if (move != null)
                return move;
        } catch (JSONException | ClassCastException notAMove) {
            // answered below
        }
        throw new HttpProcessingException(400);
    }

    private String deck(FreeTable table, Player player, String name, boolean library, long now) throws HttpProcessingException {
        SwccgDeck deck = name == null ? null : _deckDao.getDeckForPlayer(library ? getLibrarian() : player, name);
        return deck == null ? "That deck is not there any more." : table.bringDeck(player.getName(), deck.getCards(), deck.getCardsOutsideDeck(), now);
    }

    private FreeTable need(String code) throws HttpProcessingException {
        FreeTable table = _tables.find(code);
        if (table == null)
            throw new HttpProcessingException(404);
        return table;
    }

    /** What somebody without a seat may know. */
    private static Map<String, Object> row(FreeTable table, Player viewer) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("code", table.code());
        row.put("host", table.host());
        row.put("people", table.people());
        row.put("room", table.hasRoom());
        row.put("watch", table.watchersAllowed());
        if (viewer != null)
            row.put("viewer", viewer.getName());
        return row;
    }

    private static void json(ResponseWriter responseWriter, Object body) {
        responseWriter.writeJsonResponse(JSON.toJSONString(body, SerializerFeature.DisableCircularReferenceDetect));
    }
}
