package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.db.GameHistoryDAO;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.metrics.GameMetrics;
import com.gempukku.swccgo.metrics.MetricsEventType;
import com.gempukku.swccgo.metrics.MetricsRecorder;
import com.gempukku.swccgo.metrics.MetricsService;
import com.gempukku.swccgo.metrics.ReturningPlayers;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Visitor statistics (docs/statistics.md).
 * <ul>
 * <li>{@code POST /metrics/visit} (page=hall|start) and {@code POST /metrics/click} (target, path): from anyone's browser,
 * through js/gemp-016/visitStats.js. The answer is always the same and says nothing.</li>
 * <li>{@code POST /metrics/game} (gameId, answer=fine|off): how a finished game ran, from its players, once from each.</li>
 * <li>{@code GET /metrics}: the totals by day and week, for admins only.</li>
 * </ul>
 */
public class MetricsRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private static final Logger LOG = LogManager.getLogger(MetricsRequestHandler.class);
    static final int DAYS = 30;
    static final int WEEKS = 12;
    /** What one address may send in an hour. Many players can share an address. */
    static final int MOST_PER_HOUR = 100;
    private static final int MOST_ADDRESSES = 20_000;
    private static final long HOUR_MS = 60L * 60 * 1000;
    /** What the page shows, and the total it comes from. */
    private static final String[][] COLUMNS = {
            {"hall", "visit_hall"}, {"start", "visit_start"}, {"started", "game_start"}, {"finished", "game_finished"}, {"left", "game_abandoned"}};

    private final MetricsRecorder _recorder;
    private final MetricsService _service;
    /** How much each address sent in this hour. In memory only, and forgotten every hour. */
    private final Map<String, Integer> _sent = new HashMap<>();
    private long _hour;
    /** The seats that have answered; a game can be asked about for a few minutes only. */
    private final Map<String, Boolean> _answered = new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > 2000;
        }
    };
    private final GameMetrics _gameMetrics;
    private final SwccgoServer _swccgoServer;
    private final SwccgoFormatLibrary _formats;
    private final GameHistoryDAO _gameHistory;

    public MetricsRequestHandler(Map<Type, Object> context) {
        super(context);
        _recorder = extractObject(context, MetricsRecorder.class);
        _service = extractObject(context, MetricsService.class);
        _gameMetrics = extractObject(context, GameMetrics.class);
        _swccgoServer = extractObject(context, SwccgoServer.class);
        _formats = extractObject(context, SwccgoFormatLibrary.class);
        _gameHistory = extractObject(context, GameHistoryDAO.class);
    }

    /** Whether the browser sends Do Not Track or Global Privacy Control. */
    static boolean asksNotToTrack(HttpRequest request) {
        return "1".equals(request.headers().get("DNT")) || "1".equals(request.headers().get("Sec-GPC"));
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        String path = uri.contains("?") ? uri.substring(0, uri.indexOf('?')) : uri;
        if (path.isEmpty() && request.method() == HttpMethod.GET)
            totals(request, responseWriter);
        else if (path.equals("/visit") && request.method() == HttpMethod.POST)
            count(MetricsEventType.VISIT, request, responseWriter, remoteIp, "page");
        else if (path.equals("/click") && request.method() == HttpMethod.POST)
            count(MetricsEventType.OUTBOUND_CLICK, request, responseWriter, remoteIp, "target", "path");
        else if (path.equals("/game") && request.method() == HttpMethod.POST)
            game(request, responseWriter);
        else
            responseWriter.writeError(404);
    }

    private void game(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            String gameId = getFormParameterSafely(form, "gameId"), answer = getFormParameterSafely(form, "answer");
            if (gameId == null || !"fine".equals(answer) && !"off".equals(answer))
                throw new HttpProcessingException(400);
            Player player = resolveGameParticipant(request, null, gameId);
            SwccgGameMediator game = _swccgoServer.getGameById(gameId);
            if (game == null || !game.isFinished() || !game.isPlayerPlaying(player.getName()))
                throw new HttpProcessingException(404);
            if (_gameMetrics != null && firstAnswer(gameId + " " + player.getName()))
                _gameMetrics.answered(game, "fine".equals(answer), getLoggedUser(request) != null);
        } finally {
            form.destroy();
        }
        json(responseWriter, "{}");
    }

    private synchronized boolean firstAnswer(String seat) {
        return _answered.put(seat, true) == null;
    }

    private void count(MetricsEventType event, HttpRequest request, ResponseWriter responseWriter, String remoteIp, String... keys) throws Exception {
        Map<String, String> details = new LinkedHashMap<>();
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            for (String key : keys) {
                String value = getFormParameterSafely(form, key);
                if (value != null)
                    details.put(key, value);
            }
        } finally {
            form.destroy();
        }
        try {
            event.validatedDetails(details);
        } catch (IllegalArgumentException exp) {
            throw new HttpProcessingException(400);
        }
        if (_recorder != null && mayCount(remoteIp, System.currentTimeMillis())) {
            _recorder.record(event, GameMetrics.anonymousId(getGuestId(request)), null, getLoggedUser(request) != null,
                    asksNotToTrack(request), details);
        }
        json(responseWriter, "{}");
    }

    synchronized boolean mayCount(String address, long now) {
        if (now / HOUR_MS != _hour) {
            _hour = now / HOUR_MS;
            _sent.clear();
        }
        if (_sent.size() >= MOST_ADDRESSES && !_sent.containsKey(address))
            return false;
        return _sent.merge(String.valueOf(address), 1, Integer::sum) <= MOST_PER_HOUR;
    }

    private void totals(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        if (!getResourceOwnerSafely(request, null).hasType(Player.Type.ADMIN))
            throw new HttpProcessingException(403);
        Map<String, Object> answer = new LinkedHashMap<>();
        try {
            LocalDate today = _service.today();
            LocalDate thisWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            Map<LocalDate, Map<String, Integer>> counts = _service.countsSince(thisWeek.minusWeeks(WEEKS - 1));
            List<Object> days = new ArrayList<>();
            for (int i = 0; i < DAYS; i++)
                days.add(row(today.minusDays(i), List.of(counts.getOrDefault(today.minusDays(i), Map.of()))));
            List<Object> weeks = new ArrayList<>();
            for (int i = 0; i < WEEKS; i++) {
                LocalDate monday = thisWeek.minusWeeks(i);
                List<Map<String, Integer>> week = new ArrayList<>();
                for (int day = 0; day < 7; day++)
                    week.add(counts.getOrDefault(monday.plusDays(day), Map.of()));
                weeks.add(row(monday, week));
            }
            List<Map<String, Integer>> all = new ArrayList<>(counts.values());
            answer.put("available", true);
            answer.put("ranByBot", ranBy(all, "bot"));
            answer.put("ranByFormat", ranBy(all, "format"));
            answer.put("days", days);
            answer.put("weeks", weeks);
            answer.put("returning", returning(today));
        } catch (RuntimeException exp) {
            LOG.warn("The statistics could not be read", exp);
            answer.clear();
            answer.put("available", false);
        }
        json(responseWriter, JSON.toJSONString(answer, SerializerFeature.DisableCircularReferenceDetect));
    }

    /** By the month of the first game: {month, players, back: [[played again, of], ...] for days 1-7, 8-30 and 31-90}. */
    private List<Object> returning(LocalDate today) {
        List<Object> months = new ArrayList<>();
        if (_gameHistory != null)
            for (ReturningPlayers.Cohort cohort : ReturningPlayers.byMonth(_gameHistory.getDaysPlayed().values(), today)) {
                Map<String, Object> month = new LinkedHashMap<>();
                month.put("month", cohort.month().toString());
                month.put("players", cohort.players());
                month.put("back", cohort.back());
                months.add(month);
            }
        return months;
    }

    /** One line of the page: for each column all, of guests and of members, and a few plain numbers. */
    private static Map<String, Object> row(LocalDate from, List<Map<String, Integer>> days) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("from", from.toString());
        for (String[] column : COLUMNS)
            row.put(column[0], new int[]{sum(days, column[1]), sum(days, column[1] + "_guest"), sum(days, column[1] + "_member")});
        row.put("cancelled", sum(days, "game_end_cancelled"));
        row.put("resumed", sum(days, "game_resume"));
        row.put("signups", sum(days, "signup_after_guest"));
        row.put("frontpage", sum(days, "play_click_frontpage"));
        row.put("turn3", sum(days, "turn_reached_3"));
        row.put("turn5", sum(days, "turn_reached_5"));
        row.put("turn10", sum(days, "turn_reached_10"));
        row.put("wiki", sum(days, "outbound_click_wiki"));
        row.put("site", sum(days, "outbound_click_site"));
        row.put("ran", ran(days, ""));
        return row;
    }

    /** How games ran, by the answers of their players: fine, and something off. */
    private static int[] ran(List<Map<String, Integer>> days, String of) {
        return of.isEmpty() ? new int[]{sum(days, "game_feedback_fine"), sum(days, "game_feedback_off")}
                : new int[]{sum(days, "feedback_fine_" + of), sum(days, "feedback_off_" + of)};
    }

    /** The same for each bot or each format that was answered about, all the days together, the most answers first. */
    private Map<String, int[]> ranBy(List<Map<String, Integer>> days, String what) {
        Map<String, int[]> found = new LinkedHashMap<>();
        String start = "feedback_(fine|off)_" + what + "_";
        days.stream().flatMap(day -> day.keySet().stream()).filter(key -> key.matches(start + ".+")).map(key -> key.replaceFirst(start, "")).distinct()
                .map(key -> Map.entry(key, ran(days, what + "_" + key))).sorted(Comparator.comparing(entry -> -entry.getValue()[0] - entry.getValue()[1]))
                .forEach(entry -> found.put(what.equals("format") ? formatName(entry.getKey()) : entry.getKey(), entry.getValue()));
        return found;
    }

    private String formatName(String code) {
        if (_formats != null)
            for (SwccgFormat format : _formats.getAllFormats().values())
                if (format.getCode().equalsIgnoreCase(code))
                    return format.getName();
        return code;
    }

    private static int sum(List<Map<String, Integer>> days, String metric) {
        int sum = 0;
        for (Map<String, Integer> day : days)
            sum += day.getOrDefault(metric, 0);
        return sum;
    }

    private static void json(ResponseWriter responseWriter, String json) {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Content-Type", "application/json; charset=UTF-8");
        headers.put("Cache-Control", "no-store");
        responseWriter.writeByteResponse(json.getBytes(StandardCharsets.UTF_8), headers);
    }
}
