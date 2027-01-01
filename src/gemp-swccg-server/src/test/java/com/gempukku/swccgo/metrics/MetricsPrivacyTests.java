package com.gempukku.swccgo.metrics;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Nothing that says who somebody is can get into the statistics, neither as a field nor as a value. */
public class MetricsPrivacyTests {
    private static final Map<MetricsEventType, Map<String, String>> GOOD = Map.ofEntries(
            Map.entry(MetricsEventType.VISIT, Map.of("page", "hall")),
            Map.entry(MetricsEventType.PLAY_CLICK, Map.of("source", "direct")),
            Map.entry(MetricsEventType.MINIGAME_START, Map.of("game", "sabacc")),
            Map.entry(MetricsEventType.GAME_START, Map.of("side", "both", "bot", "none")),
            Map.entry(MetricsEventType.TURN_REACHED, Map.of("turn", "5", "phase", "DEPLOY")),
            Map.entry(MetricsEventType.GAME_END, Map.of("result", "finished", "turns", "9", "active_minutes", "40", "total_minutes", "45")),
            Map.entry(MetricsEventType.GAME_ABANDONED, Map.of("last_turn", "2", "last_phase", "MOVE", "waiting_for", "person", "active_minutes", "4", "total_minutes", "34")),
            Map.entry(MetricsEventType.GAME_FEEDBACK, Map.of("answer", "fine", "bot", "yoda", "format", "open")),
            Map.entry(MetricsEventType.GAME_RESUME, Map.of("days_since_last_visit", "0")),
            Map.entry(MetricsEventType.SIGNUP_AFTER_GUEST, Map.of("turns_played", "3")),
            Map.entry(MetricsEventType.OUTBOUND_CLICK, Map.of("target", "wiki", "path", "/card")));

    @Test
    public void NoForbiddenFieldGetsIn() {
        for (MetricsEventType event : MetricsEventType.values()) {
            assertEquals(GOOD.get(event), event.validatedDetails(GOOD.get(event)));
            for (String field : List.of("ip", "ip_address", "username", "name", "email", "user_agent", "location", "chat", "deck", "decklist", "password", "token", "IP", "Email", "opponent")) {
                Map<String, String> details = new HashMap<>(GOOD.get(event));
                details.put(field, "1");
                assertThrows(IllegalArgumentException.class, () -> event.validatedDetails(details), event + " " + field);
            }
        }
    }

    @Test
    public void NoFieldTakesFreeText() {
        for (MetricsEventType event : MetricsEventType.values()) {
            for (String field : event.allowedKeys()) {
                for (String text : List.of("Luke", "luke@example.com", "203.0.113.7", "/wiki/User:Luke", "1 Luke", "-1", "", "1234567")) {
                    Map<String, String> details = new HashMap<>(GOOD.get(event));
                    details.put(field, text);
                    assertThrows(IllegalArgumentException.class, () -> event.validatedDetails(details), event + " " + field + " " + text);
                }
                Map<String, String> missing = new HashMap<>(GOOD.get(event));
                missing.remove(field);
                assertThrows(IllegalArgumentException.class, () -> event.validatedDetails(missing), event + " without " + field);
            }
        }
    }

    @Test
    public void ARefusedEventIsDroppedAndNotThrown() {
        InMemoryMetricsDAO dao = new InMemoryMetricsDAO();
        MetricsRecorder recorder = new MetricsRecorder(new MetricsService(dao, Clock.systemUTC()));
        recorder.start();
        recorder.record(MetricsEventType.VISIT, null, null, true, false, Map.of("page", "hall", "name", "Luke"));
        recorder.record(null, null, null, true, false, Map.of());
        recorder.record(MetricsEventType.VISIT, null, null, true, false, Map.of("page", "hall"));
        recorder.stop();
        assertEquals(1, dao.allEvents().size());
    }

    @Test
    public void AGuestsIdInTheStatisticsIsNotTheirGuestId() {
        String id = GameMetrics.anonymousId("guest-abc123def456");
        assertEquals(id, GameMetrics.anonymousId("guest-abc123def456"));
        assertNotEquals(id, GameMetrics.anonymousId("guest-abc123def457"));
        assertFalse(id.contains("abc123"));
        assertNull(GameMetrics.anonymousId(null));
    }
}
