package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.bugreport.PlayerNotices;
import com.gempukku.swccgo.db.NoticeDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.guest.GuestSeatPlayer;
import com.gempukku.swccgo.looks.LookCatalog;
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
 * What a player finds after a game and in the hall, only about themselves.
 * <ul>
 * <li>{@code GET /notices}: thanks and other small notices; {@code POST /notices/read}: they are read.</li>
 * <li>{@code GET /notices/after?gameId=}: the replay of a game that just ended, also for a guest: the game link, which
 * opens on the public view and whose View list reaches every seat, or the player's own replay when there is no game link;
 * and the credits that the game paid the player, or why it paid none.</li>
 * <li>{@code GET /notices/games?gameId=}: whom the player can thank, for the game that just ended or for the last games.</li>
 * <li>{@code POST /notices/thanks} (game, player, words): 400 no such words, 404 no finished game with this player, 409 thanked already.</li>
 * </ul>
 */
public class NoticeRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final PlayerNotices _notices;
    private final SwccgoServer _swccgoServer;

    public NoticeRequestHandler(Map<Type, Object> context) {
        super(context);
        _notices = extractObject(context, PlayerNotices.class);
        _swccgoServer = extractObject(context, SwccgoServer.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        String path = uri.contains("?") ? uri.substring(0, uri.indexOf('?')) : uri;
        boolean get = request.method() == HttpMethod.GET, post = request.method() == HttpMethod.POST;
        if (path.equals("/after") && get) {
            after(request, responseWriter);
            return;
        }
        Player player = getResourceOwnerSafely(request, null);
        if (path.isEmpty() && get) {
            write(responseWriter, Map.of("notices", received(player)));
        } else if (path.equals("/games") && get) {
            write(responseWriter, Map.of("games", games(player, getQueryParameterSafely(new QueryStringDecoder(request.uri()), "gameId"))));
        } else if (path.equals("/read") && post) {
            _notices.read(player.getId());
            write(responseWriter, Map.of("read", true));
        } else if (path.equals("/thanks") && post) {
            send(player, request);
            write(responseWriter, Map.of("sent", true));
        } else {
            throw new HttpProcessingException(404);
        }
    }

    private void after(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        String gameId = getQueryParameterSafely(new QueryStringDecoder(request.uri()), "gameId");
        if (gameId == null)
            throw new HttpProcessingException(400);
        Player player = resolveGameParticipant(request, null, gameId);
        SwccgGameMediator game = _swccgoServer.getGameById(gameId);
        if (game == null || !game.isPlayerPlaying(player.getName()))
            throw new HttpProcessingException(404);
        // Replays are filed by account; a guest's by the seat
        String folder = (player instanceof GuestSeatPlayer ? player.getName() : String.valueOf(player.getId())) + "$";
        Map<String, Object> answer = new LinkedHashMap<>();
        // The game link opens on the player's own view; its View list reaches the other seats once the game is over
        String own = game.getReplayIds().stream().filter(id -> id.startsWith(folder)).findFirst().orElse(null);
        String gameLink = game.getReplayIds().stream().filter(id -> id.startsWith(com.gempukku.swccgo.game.GameRecorder.GAME_LINK + "$")).findFirst().orElse(null);
        // A tournament still being played gives each player their own unguessable recording, not the shared game link
        String secret = own != null && own.indexOf('$') > 0 ? own : null;
        boolean shared = gameLink != null && own != null && own.endsWith("$" + gameId);
        answer.put("replay", shared ? gameLink : secret != null ? secret : own);
        // What the game paid this player, or why not (#2001); nobody is told about the other one
        Map<String, Object> credits = game.getCreditLine(player.getName());
        if (credits != null && !credits.isEmpty())
            answer.put("credits", credits);
        write(responseWriter, answer);
    }

    private List<Map<String, Object>> received(Player player) {
        List<Map<String, Object>> shown = new ArrayList<>();
        for (NoticeDAO.Notice notice : _notices.to(player.getId())) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("kind", notice.kind());
            row.put("from", notice.from());
            row.put("words", notice.words());
            if (NoticeDAO.GIFT.equals(notice.kind())) { // "force mat-hoth"
                String[] parts = notice.words().split(" ", 2);
                LookCatalog.Item item = parts.length < 2 ? null : LookCatalog.get().item(parts[1]);
                row.put("words", parts[0]);
                if (item != null)
                    row.put("gift", Map.of("kind", item.kind().code, "name", item.name()));
            }
            row.put("time", notice.created().getTime());
            row.put("new", !notice.seen());
            shown.add(row);
        }
        return shown;
    }

    private List<Map<String, Object>> games(Player player, String gameId) throws HttpProcessingException {
        SwccgGameMediator game = null;
        if (gameId != null) {
            game = _swccgoServer.getGameById(gameId);
            if (game == null)
                throw new HttpProcessingException(404);
        }
        List<Map<String, Object>> shown = new ArrayList<>();
        for (NoticeDAO.Partner partner : _notices.partners(player.getId(), game)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("game", partner.game());
            row.put("playerId", partner.playerId());
            row.put("player", partner.player());
            row.put("format", partner.formatName());
            row.put("time", partner.end().getTime());
            shown.add(row);
        }
        return shown;
    }

    private void send(Player player, HttpRequest request) throws Exception {
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            int other;
            try {
                other = Integer.parseInt(String.valueOf(getFormParameterSafely(form, "player")));
            } catch (NumberFormatException exp) {
                throw new HttpProcessingException(400);
            }
            switch (_notices.thank(player.getId(), getFormParameterSafely(form, "game"), other, getFormParameterSafely(form, "words"))) {
                case SENT -> { }
                case NO_SUCH_WORDS -> throw new HttpProcessingException(400);
                case NO_SUCH_GAME -> throw new HttpProcessingException(404);
                case ONCE_ALREADY -> throw new HttpProcessingException(409);
                case NOT_AVAILABLE -> throw new HttpProcessingException(503);
            }
        } finally {
            form.destroy();
        }
    }

    private static void write(ResponseWriter responseWriter, Object answer) {
        responseWriter.writeJsonResponse(JSON.toJSONString(answer, com.alibaba.fastjson.serializer.SerializerFeature.DisableCircularReferenceDetect));
    }
}
