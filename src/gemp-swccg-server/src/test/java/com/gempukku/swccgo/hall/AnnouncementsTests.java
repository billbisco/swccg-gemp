package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.db.PlayerGameSettingsDAO;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

/** Who sees the announcement of the Game Hall, and when. */
public class AnnouncementsTests {
    private static final long HOUR = 3_600_000, NOW = 1_800_000_000_000L;
    private static final int LEIA = 3, LUKE = 4;

    /** The settings table. */
    private static class Table implements PlayerGameSettingsDAO {
        final Map<Integer, Map<String, String>> rows = new HashMap<>();
        boolean broken;
        int reads;

        @Override
        public Map<String, String> load(int playerId) {
            reads++;
            if (broken)
                throw new RuntimeException("no database");
            return rows.getOrDefault(playerId, Map.of());
        }

        @Override
        public void save(int playerId, String form, String format, String options) {
            rows.computeIfAbsent(playerId, id -> new HashMap<>()).put(form + "|" + format, options);
            if (options == null)
                rows.get(playerId).remove(form + "|" + format);
        }
    }

    private final Table table = new Table();
    private final AtomicLong clock = new AtomicLong(NOW);
    private Announcements announcements = restarted();

    private Announcements restarted() {
        return new Announcements(table, clock::get);
    }

    private String seenBy(int player) {
        Announcements.Announcement announcement = announcements.forPlayer(player);
        return announcement == null ? null : announcement.title();
    }

    private String wrong(String title, String text, long start, long end) {
        return assertThrows(IllegalArgumentException.class, () -> announcements.check(title, text, start, end)).getMessage();
    }

    @Test
    public void EverybodySeesItFromTheStartUntilTheEnd() {
        announcements.post("Later", "x", NOW + HOUR, NOW + 2 * HOUR);
        assertNull(seenBy(LEIA));
        assertEquals("an administrator sees that it waits", "Later", announcements.current().title());
        clock.set(NOW + HOUR);
        assertEquals("Later", seenBy(LEIA));
        clock.set(NOW + 2 * HOUR - 1);
        assertEquals("Later", seenBy(LUKE));
        clock.set(NOW + 2 * HOUR);
        assertNull(seenBy(LUKE));
        assertNull(announcements.current());
    }

    @Test
    public void WhoHasReadItNeverSeesItAgainAlsoAfterARestart() {
        String id = announcements.post("News", "x", 0, NOW + 5 * HOUR).id();
        announcements.dismiss(LEIA, id);
        assertNull(seenBy(LEIA));
        assertEquals("News", seenBy(LUKE));
        announcements = restarted();
        clock.set(NOW + 4 * HOUR);
        assertNull(seenBy(LEIA));
        assertEquals("News", seenBy(LUKE));
    }

    @Test
    public void AReminderComesAfterAnHourAlsoAfterARestart() {
        String id = announcements.post("News", "x", 0, NOW + 5 * HOUR).id();
        announcements.remindLater(LEIA, id);
        clock.set(NOW + HOUR - 1);
        assertNull(seenBy(LEIA));
        announcements = restarted();
        assertNull(seenBy(LEIA));
        clock.set(NOW + HOUR);
        assertEquals("News", seenBy(LEIA));
    }

    @Test
    public void ANewOneIsForEverybodyAndAnOldAnswerDoesNotTouchIt() {
        String first = announcements.post("One", "x", 0, NOW + HOUR).id();
        announcements.dismiss(LEIA, first);
        String second = announcements.post("Two", "x", 0, NOW + HOUR).id();
        assertNotEquals("also in the same millisecond", first, second);
        assertEquals("Two", seenBy(LEIA));
        announcements.dismiss(LEIA, first);
        assertEquals("Two", seenBy(LEIA));
        announcements.end();
        assertNull(seenBy(LEIA));
        announcements = restarted();
        assertNull(seenBy(LEIA));
    }

    @Test
    public void TheTextIsKeptAsItWasTypedInPlainCharacters() {
        String text = "<script>alert(1)</script> \"é\" \uD83D\uDE80\nhttps://example.com";
        announcements.post("  Big \n news ", text, 0, NOW + HOUR);
        assertTrue(table.rows.get(0).get("announcement|current").chars().allMatch(c -> c < 128));
        announcements = restarted();
        assertEquals("Big news", seenBy(LEIA));
        assertEquals(text, announcements.forPlayer(LEIA).text());
    }

    @Test
    public void WhatCanNotBePostedIsRefusedWithTheReason() {
        assertTrue(wrong(" ", "x", 0, NOW + HOUR).contains("title"));
        assertTrue(wrong("a", null, 0, NOW + HOUR).contains("text"));
        assertTrue(wrong("a".repeat(81), "x", 0, NOW + HOUR).contains("80"));
        assertTrue(wrong("a", "x".repeat(1001), 0, NOW + HOUR).contains("1000"));
        assertTrue(wrong("a", "x", 0, 0).contains("end"));
        assertTrue(wrong("a", "x", NOW + 2 * HOUR, NOW + HOUR).contains("end"));
        assertTrue(wrong("a", "x", 0, NOW + 61 * 24 * HOUR).contains("60 days"));
        announcements.check("a", "x", 0, NOW + HOUR);
        assertNull("a check shows it to nobody", seenBy(LEIA));
        assertTrue(table.rows.isEmpty());
    }

    @Test
    public void TheHallDoesNotReadTheTableAtEveryRefresh() {
        for (int i = 0; i < 50; i++)
            seenBy(LEIA);
        assertEquals("one look for an announcement", 1, table.reads);
        announcements.post("News", "x", 0, NOW + HOUR);
        for (int i = 0; i < 50; i++)
            seenBy(LEIA);
        assertEquals("and one for the answer", 2, table.reads);
    }

    @Test
    public void WithoutADatabaseTheHallGoesOnAndTriesAgainAfterAMinute() {
        announcements.post("News", "x", 0, NOW + HOUR);
        announcements = restarted();
        table.broken = true;
        table.reads = 0;
        assertNull(seenBy(LEIA));
        assertNull(seenBy(LEIA));
        assertEquals(1, table.reads);
        table.broken = false;
        clock.set(NOW + 60_000);
        assertEquals("News", seenBy(LEIA));
    }
}
