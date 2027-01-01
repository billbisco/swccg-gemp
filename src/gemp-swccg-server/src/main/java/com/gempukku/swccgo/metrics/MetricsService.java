package com.gempukku.swccgo.metrics;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Writes metric events, deletes raw rows after 90 days, and rolls finished UTC days into id-free totals.
 * Nothing here stores IP addresses, usernames, emails, user agents, location, chat or decklists.
 */
public class MetricsService {
    private static final Logger LOG = LogManager.getLogger(MetricsService.class);

    public static final int RAW_RETENTION_DAYS = 90;
    /** How often the maintenance tick does the real work. */
    public static final long RUN_INTERVAL_MS = 60L * 60 * 1000;
    static final long MINUTE_MS = 60_000L;

    private final MetricsDAO _dao;
    private final Clock _clock;
    private long _nextRunAt;

    public MetricsService(MetricsDAO dao, Clock clock) {
        _dao = dao;
        _clock = clock;
    }

    public MetricsService(MetricsDAO dao) {
        this(dao, Clock.systemUTC());
    }

    /** Truncates UTC time to the minute. */
    public static long truncateToMinute(long epochMillis) {
        return (epochMillis / MINUTE_MS) * MINUTE_MS;
    }

    /**
     * Stores one event. Guest id is emptied when the browser sent Do Not Track / Global Privacy Control,
     * and when the player is logged in (the row still records {@code logged_in = true}).
     */
    public void record(MetricsRecord record) {
        store(prepare(record));
    }

    /** Checks an event and gives it its time, without storing it. Uses no database. */
    MetricsEvent prepare(MetricsRecord record) {
        if (record == null || record.event == null) {
            throw new IllegalArgumentException("Metrics event is required");
        }
        Map<String, String> details = record.event.validatedDetails(record.details);
        boolean loggedIn = record.loggedIn;
        String guestId = record.guestId;
        if (record.doNotTrack || loggedIn) {
            guestId = null;
        } else if (guestId != null && guestId.isEmpty()) {
            guestId = null;
        }
        String gameId = record.gameId;
        if (gameId != null && gameId.isEmpty()) {
            gameId = null;
        }
        long eventTime = truncateToMinute(_clock.millis());
        return new MetricsEvent(0, eventTime, record.event, guestId, gameId, loggedIn, details);
    }

    void store(MetricsEvent event) {
        _dao.insert(event);
    }

    public LocalDate today() {
        return LocalDate.ofInstant(_clock.instant(), ZoneOffset.UTC);
    }

    /**
     * The totals of each UTC day from {@code first} until now, for Admin, Statistics. Days that are not rolled up yet
     * (today, and yesterday shortly after midnight) are counted from the detailed rows.
     */
    public Map<LocalDate, Map<String, Integer>> countsSince(LocalDate first) {
        LocalDate today = today();
        Map<LocalDate, Map<String, Integer>> rolled = _dao.getDailyCounts(first, today);
        Map<LocalDate, Map<String, Integer>> result = new LinkedHashMap<>();
        for (LocalDate day = first; !day.isAfter(today); day = day.plusDays(1)) {
            Map<String, Integer> counts = rolled.get(day);
            if (counts == null && !day.isBefore(today.minusDays(1))) {
                counts = count(_dao.listBetween(startOfDay(day), startOfDay(day.plusDays(1))));
            }
            result.put(day, counts == null ? Map.of() : counts);
        }
        return result;
    }

    /**
     * Purges raw rows older than 90 days and rolls up each finished UTC day that does not yet have daily totals.
     * Cheap to call often: the real work runs about hourly.
     */
    public synchronized void processDueJobsIfTime() {
        long now = _clock.millis();
        if (now < _nextRunAt) {
            return;
        }
        _nextRunAt = now + RUN_INTERVAL_MS;
        runMaintenance(Instant.ofEpochMilli(now));
    }

    /** Purge + rollup immediately (tests and the scheduled job). */
    public void runMaintenance(Instant now) {
        long cutoff = Instant.ofEpochMilli(now.toEpochMilli())
                .atZone(ZoneOffset.UTC)
                .minusDays(RAW_RETENTION_DAYS)
                .toInstant()
                .toEpochMilli();
        int removed = _dao.deleteOlderThan(cutoff);
        if (removed > 0) {
            LOG.info("Purged " + removed + " metrics events older than " + RAW_RETENTION_DAYS + " days");
        }

        LocalDate today = LocalDate.ofInstant(now, ZoneOffset.UTC);
        LocalDate yesterday = today.minusDays(1);
        LocalDate first = today.minusDays(RAW_RETENTION_DAYS);
        for (LocalDate day = first; day.isBefore(today); day = day.plusDays(1)) {
            if (_dao.hasDailyCounts(day)) {
                continue;
            }
            long start = startOfDay(day);
            long end = startOfDay(day.plusDays(1));
            List<MetricsEvent> events = _dao.listBetween(start, end);
            if (!events.isEmpty() || day.equals(yesterday)) {
                rollupDay(day, events);
            }
        }
    }

    static long startOfDay(LocalDate day) {
        return day.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
    }

    void rollupDay(LocalDate day) {
        rollupDay(day, _dao.listBetween(startOfDay(day), startOfDay(day.plusDays(1))));
    }

    private void rollupDay(LocalDate day, List<MetricsEvent> events) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("_rolled", 1);
        counts.putAll(count(events));
        _dao.replaceDailyCounts(day, counts);
    }

    private static Map<String, Integer> count(List<MetricsEvent> events) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (MetricsEvent event : events) {
            add(counts, event.event.wireName());
            String who = event.loggedIn ? "_member" : "_guest";
            switch (event.event) {
                case VISIT -> addFor(counts, "visit_" + event.details.get("page"), who);
                case PLAY_CLICK -> add(counts, "play_click_" + event.details.get("source"));
                case GAME_START -> {
                    String side = event.details.get("side");
                    String bot = event.details.get("bot");
                    add(counts, "game_start" + who);
                    add(counts, "game_start_" + side);
                    add(counts, "game_start_" + bot);
                    add(counts, "game_start_" + side + "_" + bot);
                }
                case TURN_REACHED -> add(counts, "turn_reached_" + event.details.get("turn"));
                case GAME_END -> {
                    add(counts, "game_end_" + event.details.get("result"));
                    if (!"cancelled".equals(event.details.get("result"))) {
                        addFor(counts, "game_finished", who);
                    }
                }
                case GAME_ABANDONED -> {
                    add(counts, "game_abandoned" + who);
                    add(counts, "game_abandoned_turn_" + event.details.get("last_turn"));
                }
                case GAME_FEEDBACK -> {
                    String answer = event.details.get("answer");
                    add(counts, "game_feedback_" + answer);
                    // At most 64 characters: the column
                    add(counts, "feedback_" + answer + "_bot_" + event.details.get("bot"));
                    add(counts, "feedback_" + answer + "_format_" + event.details.get("format"));
                }
                case OUTBOUND_CLICK -> add(counts, "outbound_click_" + event.details.get("target"));
                default -> {
                }
            }
        }
        return counts;
    }

    private static void addFor(Map<String, Integer> counts, String metric, String who) {
        add(counts, metric);
        add(counts, metric + who);
    }

    private static void add(Map<String, Integer> counts, String metric) {
        counts.merge(metric, 1, Integer::sum);
    }
}
