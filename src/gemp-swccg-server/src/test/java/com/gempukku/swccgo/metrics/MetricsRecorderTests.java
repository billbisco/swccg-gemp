package com.gempukku.swccgo.metrics;

import com.gempukku.swccgo.db.DbAccess;
import org.apache.commons.dbcp2.BasicDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Counting never waits, never throws, and complains once an hour. */
@Timeout(60)
public class MetricsRecorderTests {
    private static void visit(MetricsRecorder recorder) {
        recorder.record(MetricsEventType.VISIT, null, null, false, false, Map.of("page", "start"));
    }

    @Test
    public void ADatabaseThatHangsHoldsNobodyUpAndTheQueueStaysSmall() {
        CountDownLatch away = new CountDownLatch(1);
        MetricsDAO dao = mock(MetricsDAO.class);
        doAnswer(call -> {
            away.await();
            return null;
        }).when(dao).insert(any());
        MetricsRecorder recorder = new MetricsRecorder(new MetricsService(dao, Clock.systemUTC()));
        recorder.start();
        long before = System.nanoTime();
        for (int i = 0; i < 5000; i++)
            visit(recorder);
        assertTrue(System.nanoTime() - before < 5_000_000_000L);
        assertTrue(recorder.waiting() <= MetricsRecorder.QUEUE_SIZE);
        assertEquals(1, recorder.timesLogged());
        away.countDown();
        recorder.stop();
    }

    @Test
    public void WithoutTheTablesNothingBreaks() throws Exception {
        // What MariaDB says when metrics_event and metrics_daily are not there
        BasicDataSource source = mock(BasicDataSource.class);
        java.sql.Connection connection = mock(java.sql.Connection.class);
        when(source.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenThrow(new SQLException("Table 'gemp-swccg.metrics_event' doesn't exist", "42S02", 1146));
        DbAccess access = mock(DbAccess.class);
        when(access.getDataSource()).thenReturn(source);
        MetricsService service = new MetricsService(new DbMetricsDAO(access));
        MetricsRecorder recorder = new MetricsRecorder(service);
        recorder.start();
        for (int i = 0; i < 20; i++)
            visit(recorder);
        recorder.stop();
        //test1: each was tried, and the log has one line
        verify(connection, times(20)).prepareStatement(anyString());
        assertEquals(0, recorder.waiting());
        assertEquals(1, recorder.timesLogged());
        //test2: the page of the admins is told so (MetricsRequestTests shows what it says)
        assertThrows(RuntimeException.class, () -> service.countsSince(service.today()));
    }

    @Test
    public void TodayAndAnUnfinishedYesterdayAreCountedFromTheRows() {
        InMemoryMetricsDAO dao = new InMemoryMetricsDAO();
        Instant now = Instant.parse("2026-10-21T00:20:00Z");
        MetricsService service = new MetricsService(dao, Clock.fixed(now, ZoneOffset.UTC));
        LocalDate today = LocalDate.of(2026, 10, 21);
        dao.replaceDailyCounts(today.minusDays(2), Map.of("visit_hall", 4));
        service.record(new MetricsRecord(MetricsEventType.VISIT, null, null, true, false, Map.of("page", "hall")));
        dao.insert(new MetricsEvent(0, now.minusSeconds(3600).toEpochMilli(), MetricsEventType.GAME_END, null, null, false,
                Map.of("result", "cancelled", "turns", "1", "active_minutes", "1", "total_minutes", "1")));
        dao.insert(new MetricsEvent(0, now.minusSeconds(3600).toEpochMilli(), MetricsEventType.GAME_END, null, null, false,
                Map.of("result", "bot_won", "turns", "9", "active_minutes", "1", "total_minutes", "1")));
        Map<LocalDate, Map<String, Integer>> counts = service.countsSince(today.minusDays(3));
        assertEquals(4, counts.size());
        assertEquals(Map.of(), counts.get(today.minusDays(3)));
        assertEquals(4, counts.get(today.minusDays(2)).get("visit_hall"));
        //test1: a cancelled game is not a finished one
        assertEquals(1, counts.get(today.minusDays(1)).get("game_finished"));
        assertEquals(1, counts.get(today.minusDays(1)).get("game_finished_guest"));
        assertEquals(1, counts.get(today.minusDays(1)).get("game_end_cancelled"));
        assertEquals(1, counts.get(today).get("visit_hall_member"));
        assertNull(counts.get(today).get("visit_hall_guest"));
    }
}
