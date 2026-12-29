package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class AchievementBoardTests {
    @Test
    public void catalogKeepsKnownRowsAndAddsTheLifeForcePair() {
        assertEquals("Got Him!", AchievementCatalog.name("got-him"));
        assertEquals(1, AchievementCatalog.points("got-him"));
        assertEquals(5, AchievementCatalog.points("shell-hold-together"));
        assertEquals(1, AchievementCatalog.points("that-is-why-you-fail"));
        assertTrue(AchievementCatalog.ids().contains("test-got-him"));
        assertTrue(AchievementCatalog.entries().size() > 250);
        assertTrue(AchievementCatalog.entries().stream().noneMatch(entry -> entry.id().startsWith("test-")));
        assertTrue(AchievementCatalog.entries().stream().anyMatch(entry ->
                "shell-hold-together".equals(entry.id())
                        && "Game".equals(entry.group())
                        && "Generic".equals(entry.side())));
        assertTrue(AchievementCatalog.entries().stream().anyMatch(entry ->
                "Higher Total".equals(entry.name())
                        && "Jedi & Sith".equals(entry.group())
                        && "Generic".equals(entry.side())));
        assertTrue(AchievementCatalog.entries().stream().anyMatch(entry ->
                "Got Him!".equals(entry.name())
                        && "Battle".equals(entry.group())
                        && "Generic".equals(entry.side())));
        assertTrue(AchievementCatalog.entries().stream().anyMatch(entry ->
                "Full of Surprises".equals(entry.name())
                        && "Jedi & Sith".equals(entry.group())
                        && "Light Side".equals(entry.side())));
        assertTrue(AchievementCatalog.entries().stream().noneMatch(entry ->
                entry.group().contains("—")
                        || entry.group().contains("Premiere")
                        || entry.group().contains("[[")));
    }

    @Test
    public void goldStaysAndTheEarliestRecordingIsTheReplay() {
        List<PlayerEarn> earns = List.of(
                new PlayerEarn("got-him", "silver", 10L, null, "rec-a"),
                new PlayerEarn("got-him", "gold", 30L, "Worlds", "rec-b"),
                new PlayerEarn("shell-hold-together", "silver", 5L, null, null));

        List<AchievementBoard.Tile> tiles = AchievementBoard.tiles(AchievementCatalog.entries(), earns, "Han");
        AchievementBoard.Tile gotHim = tile(tiles, "got-him");
        assertEquals("gold", gotHim.metal());
        assertEquals(2, gotHim.count());
        assertEquals(Long.valueOf(10L), gotHim.firstEarnedAt());
        assertEquals("~game$rec-a", gotHim.replay());

        AchievementBoard.Tile held = tile(tiles, "shell-hold-together");
        assertEquals("silver", held.metal());
        assertEquals(1, held.count());
        assertNull(held.replay());

        AchievementBoard.Tile missed = tile(tiles, "that-is-why-you-fail");
        assertEquals("black", missed.metal());
        assertEquals(0, missed.count());
        assertNull(missed.replay());
        assertNull(missed.firstEarnedAt());
    }

    @Test
    public void retiredRowsAreNoLongerGrantedButOldEarnsStillShow() {
        List<String> retired = List.of("they-slipped-away", "their-majority", "they-built-it", "that-power", "their-party", "occupied");
        for (String id : retired) {
            assertTrue(id, AchievementCatalog.retired(id));
            assertFalse(id, AchievementCatalog.ids().contains(id));
            assertTrue(id, AchievementCatalog.entries().stream().noneMatch(entry -> id.equals(entry.id())));
            assertTrue(id, AchievementCatalog.allEntries().stream().anyMatch(entry -> id.equals(entry.id()) && entry.retired()));
        }
        // An old award still has its name and points for the in-game notice and totals.
        assertEquals("Their Party", AchievementCatalog.name("their-party"));
        assertEquals(1, AchievementCatalog.points("their-party"));
        assertFalse(AchievementCatalog.retired("got-him"));
        assertTrue(AchievementCatalog.ids().contains("got-him"));

        // A game report carrying a retired id stores nothing for it.
        assertTrue(AchievementGrants.decide(1, 2, null, null, 7, 100L,
                List.of(new EarnedAchievement("Han", "their-party", null)),
                java.util.Map.of("Han", 1), AchievementCatalog.ids()).isEmpty());

        // Board: the retired tile shows only for a player who earned it before, flagged retired.
        List<PlayerEarn> earns = List.of(new PlayerEarn("their-party", "silver", 10L, null, "rec-a"));
        AchievementBoard.Tile party = tile(AchievementBoard.tiles(AchievementCatalog.allEntries(), earns, "Han"), "their-party");
        assertTrue(party.retired());
        assertEquals(1, party.count());
        assertEquals(1, party.points());
        assertTrue(AchievementBoard.tiles(AchievementCatalog.allEntries(), List.of(), "Leia").stream()
                .noneMatch(t -> retired.contains(t.id())));
        assertFalse(tile(AchievementBoard.tiles(AchievementCatalog.allEntries(), earns, "Han"), "got-him").retired());
    }

    private static AchievementBoard.Tile tile(List<AchievementBoard.Tile> tiles, String id) {
        return tiles.stream().filter(tile -> id.equals(tile.id())).findFirst().orElseThrow();
    }

    /** swccg-guild/work#1449: a casual game stays private on a board that somebody else looks at. */
    @Test
    public void othersSeeNoReplayOfACasualGame() {
        List<PlayerEarn> earns = List.of(
                new PlayerEarn("got-him", "silver", 10L, null, "casual"),
                new PlayerEarn("got-him", "gold", 20L, "League", "league"),
                new PlayerEarn("i-have-you-now", "silver", 30L, null, "casual2"));

        AchievementBoard.Tile both = tileOf(AchievementBoard.forOthers(earns), "got-him");
        assertEquals("the count stays", 2, both.count());
        assertEquals("gold", both.metal());
        assertEquals(Long.valueOf(10L), both.firstEarnedAt());
        assertEquals("the league game can be watched", "~game$league", both.replay());
        assertNull(both.earns().get(0).replay());

        AchievementBoard.Tile casual = tileOf(AchievementBoard.forOthers(earns), "i-have-you-now");
        assertEquals(1, casual.count());
        assertNull(casual.replay());

        assertEquals("the player's own board keeps it", "~game$casual", tileOf(earns, "got-him").replay());
    }

    private static AchievementBoard.Tile tileOf(List<PlayerEarn> earns, String id) {
        return AchievementBoard.tiles(AchievementCatalog.allEntries(), earns, "Luke").stream()
                .filter(tile -> tile.id().equals(id)).findFirst().orElseThrow();
    }
}
