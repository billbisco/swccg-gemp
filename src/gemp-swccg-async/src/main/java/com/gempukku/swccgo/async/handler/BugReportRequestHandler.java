package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.bugreport.BugReports;
import com.gempukku.swccgo.db.BugReportDAO;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.capture.GameCapture;
import com.gempukku.swccgo.game.capture.GameCaptures;
import com.gempukku.swccgo.guest.GuestSeatPlayer;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * "Report a problem" in a game.
 * <ul>
 * <li>{@code POST /bugReports} (gameId, note): whoever plays or may watch the game. The answer says only whether it was saved.</li>
 * <li>{@code POST /bugReports/player} (player, reason, note): "Report a Player", for signed-in players. The same answer.</li>
 * <li>{@code GET /bugReports?status=open|done&start=&count=}: admins only.</li>
 * <li>{@code GET /bugReports/errors}: the captured errors of games, by cause; {@code GET /bugReports/capture?id=}: one captured
 * game as a file, for tools/game-to-test.sh (docs/errors.md). Admins only.</li>
 * <li>{@code POST /bugReports/status} (id, status=open|done): admins only.</li>
 * </ul>
 */
public class BugReportRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private static final Logger LOG = LogManager.getLogger(BugReportRequestHandler.class);
    private static final int MOST_AT_ONCE = 50;

    private final SwccgoServer _swccgoServer;
    private final BugReports _bugReports;
    private final BugReportDAO _reports;
    private final GameCaptures _captures;

    public BugReportRequestHandler(Map<Type, Object> context) {
        super(context);
        _swccgoServer = extractObject(context, SwccgoServer.class);
        _bugReports = extractObject(context, BugReports.class);
        _reports = extractObject(context, BugReportDAO.class);
        _captures = extractObject(context, GameCaptures.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        String path = uri.contains("?") ? uri.substring(0, uri.indexOf('?')) : uri;
        if (path.isEmpty() && request.method() == HttpMethod.POST)
            report(request, responseWriter);
        else if (path.isEmpty() && request.method() == HttpMethod.GET)
            list(request, responseWriter);
        else if (path.equals("/player") && request.method() == HttpMethod.POST)
            reportPlayer(request, responseWriter);
        else if (path.equals("/errors") && request.method() == HttpMethod.GET)
            errors(request, responseWriter);
        else if (path.equals("/capture") && request.method() == HttpMethod.GET)
            capture(request, responseWriter);
        else if (path.equals("/status") && request.method() == HttpMethod.POST)
            setStatus(request, responseWriter);
        else
            responseWriter.writeError(404);
    }

    private void report(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            String gameId = getFormParameterSafely(form, "gameId");
            String note = getFormParameterSafely(form, "note");
            if (gameId == null)
                throw new HttpProcessingException(400);
            Player player = resolveGameParticipant(request, getFormParameterSafely(form, "participantId"), gameId);
            SwccgGameMediator game = _swccgoServer.getGameById(gameId);
            if (game == null)
                throw new HttpProcessingException(404);
            if (!game.canWatch(player))
                throw new HttpProcessingException(403);

            Integer account = account(request, player);
            String guestId = account == null ? getGuestId(request) : null;
            // Off this thread: the log is read when the game is not busy
            GameEngineExecutor.execute(() -> {
                try {
                    BugReports.Answer answer = _bugReports.report(game, account, guestId, note);
                    switch (answer) {
                        case SAVED -> write(responseWriter, Map.of("saved", true));
                        case EMPTY -> responseWriter.writeError(400);
                        case TOO_MANY -> responseWriter.writeError(429);
                        case NOT_AVAILABLE -> responseWriter.writeError(503);
                        default -> responseWriter.writeError(500);
                    }
                } catch (RuntimeException exp) {
                    LOG.error("A bug report about game " + gameId + " was not saved", exp);
                    responseWriter.writeError(500);
                }
            });
        } finally {
            form.destroy();
        }
    }

    private void reportPlayer(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Player reporter = getResourceOwnerSafely(request, null);
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            switch (_bugReports.reportPlayer(reporter, getFormParameterSafely(form, "player"), getFormParameterSafely(form, "reason"), getFormParameterSafely(form, "note"))) {
                case SAVED -> write(responseWriter, Map.of("saved", true));
                case EMPTY -> throw new HttpProcessingException(400);
                case NO_SUCH_PLAYER -> throw new HttpProcessingException(404);
                case YOURSELF -> throw new HttpProcessingException(409);
                case TOO_MANY -> throw new HttpProcessingException(429);
                case NOT_AVAILABLE -> throw new HttpProcessingException(503);
            }
        } finally {
            form.destroy();
        }
    }

    /** The signed-in account, also when it plays on in a seat it took as a guest or an admin acts for somebody else. Null for a guest. */
    private Integer account(HttpRequest request, Player player) {
        String logged = getLoggedUser(request);
        Player account = logged != null ? _playerDao.getPlayer(logged) : player instanceof GuestSeatPlayer ? null : player;
        return account == null ? null : account.getId();
    }

    private Player admin(HttpRequest request) throws HttpProcessingException {
        Player player = getResourceOwnerSafely(request, null);
        if (!player.hasType(Player.Type.ADMIN))
            throw new HttpProcessingException(403);
        return player;
    }

    private void list(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Player admin = admin(request);
        QueryStringDecoder query = new QueryStringDecoder(request.uri());
        boolean open = !"done".equals(getQueryParameterSafely(query, "status"));
        int start = number(getQueryParameterSafely(query, "start"), 0, Integer.MAX_VALUE);
        int count = number(getQueryParameterSafely(query, "count"), 20, MOST_AT_ONCE);

        Map<String, Object> answer = new LinkedHashMap<>();
        answer.put("available", _reports.isAvailable());
        List<Map<String, Object>> shown = new ArrayList<>();
        if (_reports.isAvailable()) {
            answer.put("open", _reports.count(true, admin.getId()));
            answer.put("done", _reports.count(false, admin.getId()));
            for (BugReportDAO.Report report : _reports.list(open, start, count, admin.getId()))
                shown.add(describe(report, admin));
        }
        answer.put("reports", shown);
        write(responseWriter, answer);
    }

    private void errors(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        admin(request);
        List<Map<String, Object>> shown = new ArrayList<>();
        for (GameCaptures.Group group : _captures == null ? List.<GameCaptures.Group>of() : _captures.groups()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("cause", group.cause());
            row.put("kind", group.kind());
            row.put("count", group.count());
            row.put("first", group.first());
            row.put("last", group.last());
            row.put("message", group.message());
            row.put("captures", group.ids());
            shown.add(row);
        }
        write(responseWriter, Map.of("errors", shown));
    }

    private void capture(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Player admin = admin(request);
        String id = getQueryParameterSafely(new QueryStringDecoder(request.uri()), "id");
        String capture = _captures == null ? null : _captures.read(id);
        if (capture == null)
            throw new HttpProcessingException(404);
        // It holds every deck and the seed: an admin at this table waits for the end of the game
        SwccgGameMediator game = _swccgoServer.getGameById(JSON.parseObject(capture).getString("gameId"));
        if (game != null && !game.isFinished() && game.isPlayerPlaying(admin.getName()))
            throw new HttpProcessingException(403);
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Content-Type", "application/json; charset=UTF-8");
        headers.put("Content-Disposition", "attachment; filename=\"" + id + ".json\"");
        headers.put("Cache-Control", "no-store");
        responseWriter.writeByteResponse(capture.getBytes(StandardCharsets.UTF_8), headers);
    }

    private Map<String, Object> describe(BugReportDAO.Report report, Player admin) {
        SwccgGameMediator game = _swccgoServer.getGameById(report.gameId());
        boolean running = game != null && !game.isFinished();
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", report.id());
        row.put("time", report.created().getTime());
        row.put("open", report.open());
        row.put("reporter", report.reporter());
        row.put("reporterId", report.reporterId());
        row.put("reported", report.reported());
        row.put("reportedId", report.reportedId());
        row.put("reason", report.reason());
        row.put("gameId", report.gameId());
        row.put("format", report.formatName());
        row.put("note", report.note());
        row.put("log", report.log());
        row.put("running", running);
        row.put("replays", report.replays());
        // An admin who plays in this very game waits for its end, like any other player
        boolean hidden = running && (report.accounts().contains(admin.getId()) || game.isPlayerPlaying(admin.getName()));
        row.put("decksHidden", hidden);
        String capture = GameCapture.REPORT + "-" + report.id();
        if (!hidden && _captures != null && _captures.has(capture))
            row.put("capture", capture);
        if (!hidden)
            row.put("decks", report.decks() == null ? null : JSON.parse(report.decks()));
        return row;
    }

    private void setStatus(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Player admin = admin(request);
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            int id = number(getFormParameterSafely(form, "id"), 0, Integer.MAX_VALUE);
            String status = getFormParameterSafely(form, "status");
            if (!"open".equals(status) && !"done".equals(status))
                throw new HttpProcessingException(400);
            if (!_reports.isAvailable() || !_reports.setOpen(id, "open".equals(status), admin.getId()))
                throw new HttpProcessingException(404);
            write(responseWriter, Map.of("saved", true));
        } finally {
            form.destroy();
        }
    }

    private static int number(String text, int otherwise, int most) throws HttpProcessingException {
        if (text == null)
            return otherwise;
        try {
            int number = Integer.parseInt(text);
            if (number < 0)
                throw new HttpProcessingException(400);
            return Math.min(number, most);
        } catch (NumberFormatException exp) {
            throw new HttpProcessingException(400);
        }
    }

    private static void write(ResponseWriter responseWriter, Object answer) {
        responseWriter.writeJsonResponse(JSON.toJSONString(answer, SerializerFeature.DisableCircularReferenceDetect));
    }
}
