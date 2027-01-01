package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.bugreport.BugReports;
import com.gempukku.swccgo.bugreport.PlayerNotices;
import com.gempukku.swccgo.db.BugReportDAO;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.capture.GameCapture;
import com.gempukku.swccgo.game.capture.GameCaptures;
import com.gempukku.swccgo.guest.GuestSeatPlayer;
import com.gempukku.swccgo.logic.GameUtils;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Feedback: something a player likes, an idea, something that is broken, and reports about a player.
 * <ul>
 * <li>{@code POST /bugReports/feedback} (kind=like|idea|broken, note, mayQuote, cardId): anybody, also a guest. Only the words are kept.</li>
 * <li>{@code GET /bugReports/card?id=}: whether somebody has reported this card already; for anybody.</li>
 * <li>{@code POST /bugReports} (gameId, cardId, note, and turn, after and line for a moment of its log): something is broken in a game; whoever plays or may watch the game. The answer says only whether it was saved.</li>
 * <li>{@code POST /bugReports/player} (player, reason, note, gameId): "Report a Player", for signed-in players. The same answer.</li>
 * <li>{@code GET /bugReports?kind=like|idea|broken&status=open|done&start=&count=&sender=}: Admins only, as all that follows.</li>
 * <li>{@code GET /bugReports/players?status=&start=&count=&player=&sender=&reason=}: the reports about players, by player.</li>
 * <li>{@code GET /bugReports/errors}: the captured errors of games, by cause; {@code GET /bugReports/capture?id=}: one captured
 * game as a file, for tools/game-to-test.sh (docs/errors.md).</li>
 * <li>{@code POST /bugReports/change} (ids=1,2,3, action=open|done|fixed|delete); the answer has how many. Fixed is done, and tells who
 * reported it.</li>
 * <li>{@code GET /bugReports/export?kind=like|idea|broken|players}: all of them as a table (CSV), without decks and logs.</li>
 * <li>{@code GET /bugReports/from?sender=}: the ids of everything that this account has sent, to delete them.</li>
 * <li>{@code GET /bugReports/blocked}, {@code POST /bugReports/block} (sender, blocked=true|false): who may not send reports.</li>
 * </ul>
 */
public class BugReportRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private static final Logger LOG = LogManager.getLogger(BugReportRequestHandler.class);
    /** 423 Locked: not another reason to refuse, so that the page can say so. */
    private static final int BLOCKED = 423;
    private static final int MOST_AT_ONCE = 50;
    /** Of one player: how many reports a group has, and how many of them are written out. */
    private static final int MOST_IN_GROUP = 500, SHOWN_IN_GROUP = 20;
    private static final int MOST_CHANGED = 2000;
    private static final int MOST_EXPORTED = 20000;

    private final SwccgoServer _swccgoServer;
    private final BugReports _bugReports;
    private final BugReportDAO _reports;
    private final GameCaptures _captures;
    private final GameRecorder _recorder;
    private final PlayerNotices _notices;
    private final SwccgCardBlueprintLibrary _library;

    public BugReportRequestHandler(Map<Type, Object> context) {
        super(context);
        _swccgoServer = extractObject(context, SwccgoServer.class);
        _bugReports = extractObject(context, BugReports.class);
        _reports = extractObject(context, BugReportDAO.class);
        _captures = extractObject(context, GameCaptures.class);
        _recorder = (GameRecorder) context.get(GameRecorder.class);
        _notices = extractObject(context, PlayerNotices.class);
        _library = extractObject(context, SwccgCardBlueprintLibrary.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        String path = uri.contains("?") ? uri.substring(0, uri.indexOf('?')) : uri;
        if (path.isEmpty() && request.method() == HttpMethod.POST)
            report(request, responseWriter);
        else if (path.isEmpty() && request.method() == HttpMethod.GET)
            list(request, responseWriter);
        else if (path.equals("/feedback") && request.method() == HttpMethod.POST)
            feedback(request, responseWriter, remoteIp);
        else if (path.equals("/player") && request.method() == HttpMethod.POST)
            reportPlayer(request, responseWriter);
        else if (path.equals("/card") && request.method() == HttpMethod.GET)
            card(request, responseWriter);
        else if (path.equals("/export") && request.method() == HttpMethod.GET)
            export(request, responseWriter);
        else if (path.equals("/errors") && request.method() == HttpMethod.GET)
            errors(request, responseWriter);
        else if (path.equals("/capture") && request.method() == HttpMethod.GET)
            capture(request, responseWriter);
        else if (path.equals("/players") && request.method() == HttpMethod.GET)
            players(request, responseWriter);
        else if (path.equals("/change") && request.method() == HttpMethod.POST)
            change(request, responseWriter);
        else if (path.equals("/from") && request.method() == HttpMethod.GET)
            sentBy(request, responseWriter);
        else if (path.equals("/blocked") && request.method() == HttpMethod.GET)
            blocked(request, responseWriter);
        else if (path.equals("/block") && request.method() == HttpMethod.POST)
            block(request, responseWriter);
        else
            responseWriter.writeError(404);
    }

    private void report(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            String gameId = getFormParameterSafely(form, "gameId");
            String note = getFormParameterSafely(form, "note");
            String moment = BugReports.moment(getFormParameterSafely(form, "turn"), getFormParameterSafely(form, "after"), getFormParameterSafely(form, "line"));
            String card = getFormParameterSafely(form, "cardId");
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
                    BugReports.Answer answer = _bugReports.report(game, account, guestId, note, moment, card);
                    switch (answer) {
                        case SAVED -> write(responseWriter, Map.of("saved", true));
                        case EMPTY -> responseWriter.writeError(400);
                        case TOO_MANY -> responseWriter.writeError(429);
                        case NOT_AVAILABLE -> responseWriter.writeError(503);
                        case BLOCKED -> responseWriter.writeError(BLOCKED);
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

    private void feedback(HttpRequest request, ResponseWriter responseWriter, String remoteIp) throws Exception {
        String logged = getLoggedUser(request);
        Player account = logged == null ? null : getResourceOwnerSafely(request, null);
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            refuse(_bugReports.feedback(getFormParameterSafely(form, "kind"), account == null ? null : account.getId(), account == null ? getGuestId(request) : null,
                    remoteIp, getFormParameterSafely(form, "note"), "true".equals(getFormParameterSafely(form, "mayQuote")), getFormParameterSafely(form, "cardId")));
            write(responseWriter, Map.of("saved", true));
        } finally {
            form.destroy();
        }
    }

    /** Unless it was saved. */
    private static void refuse(BugReports.Answer answer) throws HttpProcessingException {
        switch (answer) {
            case SAVED -> { }
            case EMPTY -> throw new HttpProcessingException(400);
            case NO_SUCH_PLAYER -> throw new HttpProcessingException(404);
            case YOURSELF -> throw new HttpProcessingException(409);
            case TOO_MANY -> throw new HttpProcessingException(429);
            case NOT_AVAILABLE -> throw new HttpProcessingException(503);
            case BLOCKED -> throw new HttpProcessingException(BLOCKED);
        }
    }

    private void card(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        String id = BugReports.cardId(getQueryParameterSafely(new QueryStringDecoder(request.uri()), "id"));
        if (id == null)
            throw new HttpProcessingException(400);
        write(responseWriter, Map.of("known", _reports.isAvailable() && _reports.isCardReported(id)));
    }

    private String title(String cardId) {
        SwccgCardBlueprint card = cardId == null || _library == null ? null : _library.getSwccgoCardBlueprint(cardId);
        return card == null ? cardId : GameUtils.getDisplayTitle(card);
    }

    /** A spreadsheet reads it as a table. The words of players stay words there: none starts a formula. */
    private void export(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Player admin = admin(request);
        String asked = filter(new QueryStringDecoder(request.uri()), "kind");
        if (asked == null || !List.of(BugReportDAO.LIKE, BugReportDAO.IDEA, BugReportDAO.BROKEN, "players").contains(asked))
            throw new HttpProcessingException(400);
        boolean players = asked.equals("players");
        StringBuilder table = new StringBuilder("\uFEFF");
        line(table, "Number", "Time (UTC)", "Status", "Sender", "Player", "Reasons", "May be quoted", "Format", "Card", "Moment", "Words", "Replays");
        for (BugReportDAO.Report report : _reports.isAvailable() ? _reports.all(players ? null : asked, MOST_EXPORTED, admin.getId()) : List.<BugReportDAO.Report>of())
            line(table, String.valueOf(report.id()), report.created().toInstant().toString(), report.open() ? "open" : "done", report.reporterId() == null ? "a guest" : report.reporter(),
                    report.reported(), String.join(" ", report.reasons()), report.kind().equals(BugReportDAO.LIKE) ? report.mayQuote() ? "yes" : "no" : "", report.formatName(),
                    report.cardId() == null ? "" : report.cardId() + " " + title(report.cardId()), report.moment() == null ? "" : JSON.parseObject(report.moment()).getString("line"),
                    report.note(), String.join(" ", report.replays()));
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Content-Type", "text/csv; charset=UTF-8");
        headers.put("Content-Disposition", "attachment; filename=\"gemp-feedback-" + asked + ".csv\"");
        headers.put("Cache-Control", "no-store");
        responseWriter.writeByteResponse(table.toString().getBytes(StandardCharsets.UTF_8), headers);
    }

    private static void line(StringBuilder table, String... cells) {
        for (int i = 0; i < cells.length; i++) {
            String cell = cells[i] == null ? "" : cells[i];
            if (cell.matches("(?s)\\s*[=+\\-@].*"))
                cell = "'" + cell;
            table.append(i == 0 ? "" : ",").append('"').append(cell.replace("\"", "\"\"")).append('"');
        }
        table.append("\r\n");
    }

    private void reportPlayer(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Player reporter = getResourceOwnerSafely(request, null);
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            // A game that is gone, or that the reporter can't see, is left out: the words still count
            String gameId = getFormParameterSafely(form, "gameId");
            SwccgGameMediator game = gameId == null ? null : _swccgoServer.getGameById(gameId);
            if (game != null && !game.canWatch(reporter))
                game = null;
            refuse(_bugReports.reportPlayer(reporter, getFormParameterSafely(form, "player"), getFormParameterSafely(form, "reason"),
                    getFormParameterSafely(form, "note"), game));
            write(responseWriter, Map.of("saved", true));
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
        String sender = filter(query, "sender"), asked = filter(query, "kind");
        String kind = BugReportDAO.LIKE.equals(asked) || BugReportDAO.IDEA.equals(asked) ? asked : BugReportDAO.BROKEN;
        boolean available = _reports.isAvailable() && (kind.equals(BugReportDAO.BROKEN) || _reports.takesFeedback());
        answer.put("available", available);
        answer.put("kinds", openKinds(admin));
        List<Map<String, Object>> shown = new ArrayList<>();
        if (available) {
            answer.put("open", _reports.countOfKind(kind, true, sender));
            answer.put("done", _reports.countOfKind(kind, false, sender));
            for (BugReportDAO.Report report : _reports.ofKind(kind, open, sender, start, count))
                shown.add(describe(report, admin));
        }
        answer.put("reports", shown);
        write(responseWriter, answer);
    }

    /** How many of each kind are open, for the buttons of the page; "players" counts the reported players. */
    private Map<String, Integer> openKinds(Player admin) {
        Map<String, Integer> kinds = new LinkedHashMap<>();
        if (_reports.isAvailable())
            for (String kind : List.of(BugReportDAO.LIKE, BugReportDAO.IDEA, BugReportDAO.BROKEN))
                kinds.put(kind, _reports.countOfKind(kind, true, null));
        if (_reports.isAvailable() && _reports.takesPlayerReports())
            kinds.put("players", _reports.countReportedPlayers(true, BugReportDAO.Filter.ALL, admin.getId()));
        return kinds;
    }

    /** What an admin typed to find reports; null for nothing. */
    private String filter(QueryStringDecoder query, String name) {
        String value = getQueryParameterSafely(query, name);
        return value == null || value.isBlank() ? null : value.trim();
    }

    private void players(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Player reader = admin(request);
        int admin = reader.getId();
        QueryStringDecoder query = new QueryStringDecoder(request.uri());
        boolean open = !"done".equals(getQueryParameterSafely(query, "status"));
        int start = number(getQueryParameterSafely(query, "start"), 0, Integer.MAX_VALUE);
        int count = number(getQueryParameterSafely(query, "count"), 20, MOST_AT_ONCE);
        BugReportDAO.Filter filter = new BugReportDAO.Filter(filter(query, "player"), filter(query, "sender"), filter(query, "reason"));

        Map<String, Object> answer = new LinkedHashMap<>();
        boolean available = _reports.isAvailable() && _reports.takesPlayerReports();
        answer.put("available", available);
        answer.put("kinds", openKinds(reader));
        List<Map<String, Object>> groups = new ArrayList<>();
        if (available) {
            answer.put("open", _reports.countReportedPlayers(true, filter, admin));
            answer.put("done", _reports.countReportedPlayers(false, filter, admin));
            for (int player : _reports.reportedPlayers(open, filter, start, count, admin)) {
                List<BugReportDAO.Report> reports = _reports.aboutPlayer(player, open, filter, MOST_IN_GROUP, admin);
                if (!reports.isEmpty())
                    groups.add(describe(player, reports));
            }
        }
        answer.put("groups", groups);
        write(responseWriter, answer);
    }

    /** The reports about one player, newest first, as one item. */
    private static Map<String, Object> describe(int player, List<BugReportDAO.Report> reports) {
        Map<String, Object> group = new LinkedHashMap<>();
        group.put("playerId", player);
        group.put("player", reports.get(0).reported());
        group.put("ids", reports.stream().map(BugReportDAO.Report::id).toList());
        group.put("all", reports.size() < MOST_IN_GROUP);
        Map<String, Integer> reasons = new LinkedHashMap<>(), senders = new LinkedHashMap<>();
        for (BugReportDAO.Report report : reports) {
            report.reasons().forEach(reason -> reasons.merge(reason, 1, Integer::sum));
            senders.merge(String.valueOf(report.reporter()), 1, Integer::sum);
        }
        group.put("reasons", reasons);
        group.put("senders", senders);
        List<Map<String, Object>> shown = new ArrayList<>();
        for (BugReportDAO.Report report : reports.subList(0, Math.min(SHOWN_IN_GROUP, reports.size()))) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", report.id());
            row.put("time", report.created().getTime());
            row.put("reporter", report.reporter());
            row.put("reporterId", report.reporterId());
            row.put("reasons", report.reasons());
            row.put("note", report.note());
            row.put("games", report.games());
            row.put("replays", report.replays());
            shown.add(row);
        }
        group.put("reports", shown);
        return group;
    }

    private void sentBy(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        int admin = admin(request).getId();
        int sender = number(getQueryParameterSafely(new QueryStringDecoder(request.uri()), "sender"), 0, Integer.MAX_VALUE);
        write(responseWriter, Map.of("ids", _reports.isAvailable() ? _reports.sentBy(sender, admin) : List.of()));
    }

    private void blocked(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        admin(request);
        List<Map<String, Object>> shown = new ArrayList<>();
        for (BugReportDAO.Blocked blocked : _reports.takesPlayerReports() ? _reports.blocked() : List.<BugReportDAO.Blocked>of())
            shown.add(Map.of("id", blocked.id(), "name", blocked.name(), "since", blocked.since().getTime()));
        write(responseWriter, Map.of("blocked", shown));
    }

    private void block(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Player admin = admin(request);
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            int sender = number(getFormParameterSafely(form, "sender"), 0, Integer.MAX_VALUE);
            boolean blocked = "true".equals(getFormParameterSafely(form, "blocked"));
            if (!_reports.takesPlayerReports())
                throw new HttpProcessingException(503);
            if (_playerDao.getPlayer(sender) == null)
                throw new HttpProcessingException(404);
            _reports.setBlocked(sender, blocked, new Date());
            LOG.info("Admin " + admin.getId() + (blocked ? " stopped" : " allowed") + " the reports of account " + sender);
            write(responseWriter, Map.of("saved", true));
        } finally {
            form.destroy();
        }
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
        row.put("kind", report.kind());
        row.put("mayQuote", report.mayQuote());
        row.put("moment", report.moment() == null ? null : JSON.parse(report.moment()));
        row.put("cardId", report.cardId());
        row.put("card", title(report.cardId()));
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

    private void change(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Player admin = admin(request);
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            String text = getFormParameterSafely(form, "ids"), action = getFormParameterSafely(form, "action");
            if (text == null || !text.matches("\\d{1,18}(,\\d{1,18})*") || action == null)
                throw new HttpProcessingException(400);
            List<Long> ids = Arrays.stream(text.split(",")).map(Long::valueOf).distinct().toList();
            if (ids.size() > MOST_CHANGED)
                throw new HttpProcessingException(400);
            if (!_reports.isAvailable())
                throw new HttpProcessingException(404);
            int changed;
            switch (action) {
                case "open", "done" -> changed = _reports.setOpen(ids, action.equals("open"), admin.getId());
                case "fixed" -> {
                    int told = 0;
                    for (BugReportDAO.Report report : _reports.find(ids, admin.getId()))
                        if (report.reporterId() != null && report.reportedId() == null && _notices != null
                                && _notices.fixed(report.reporterId(), report.id(), title(report.cardId()), report.note()))
                            told++;
                    write(responseWriter, Map.of("changed", _reports.setOpen(ids, false, admin.getId()), "told", told));
                    return;
                }
                case "delete" -> {
                    List<String> replays = _reports.find(ids, admin.getId()).stream().flatMap(report -> report.replays().stream()).distinct().toList();
                    List<Long> gone = _reports.delete(ids, admin.getId());
                    if (_recorder != null)
                        _recorder.deleteReported(replays);
                    if (_captures != null)
                        gone.forEach(id -> _captures.delete(GameCapture.REPORT + "-" + id));
                    changed = gone.size();
                    LOG.info("Admin " + admin.getId() + " deleted " + changed + " reports");
                }
                default -> throw new HttpProcessingException(400);
            }
            write(responseWriter, Map.of("changed", changed));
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
