package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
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
                        && "Duels and Lightsaber Combat".equals(entry.group())
                        && "Generic".equals(entry.side())));
        assertTrue(AchievementCatalog.entries().stream().anyMatch(entry ->
                "Got Him!".equals(entry.name())
                        && "Battle".equals(entry.group())
                        && "Generic".equals(entry.side())));
        assertTrue(AchievementCatalog.entries().stream().anyMatch(entry ->
                "Full of Surprises".equals(entry.name())
                        && "Duels and Lightsaber Combat".equals(entry.group())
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
        assertEquals("Han$rec-a", gotHim.replay());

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

    private static AchievementBoard.Tile tile(List<AchievementBoard.Tile> tiles, String id) {
        return tiles.stream().filter(tile -> id.equals(tile.id())).findFirst().orElseThrow();
    }
}
