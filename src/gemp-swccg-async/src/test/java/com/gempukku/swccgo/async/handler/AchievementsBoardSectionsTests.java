package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.achievements.AchievementBoard;
import com.gempukku.swccgo.achievements.AchievementCatalog;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The achievement board sends one section per group, however the catalog files interleave groups. */
public class AchievementsBoardSectionsTests {
    @Test
    void everyGroupIsOneSectionAndEveryTileIsSentOnce() {
        List<AchievementBoard.Tile> tiles = AchievementBoard.tiles(AchievementCatalog.allEntries(), List.of(), "viewer");
        List<Map<String, Object>> groups = AchievementsRequestHandler.groups(tiles);

        Set<String> names = new HashSet<>();
        int sent = 0;
        for (Map<String, Object> group : groups) {
            assertTrue(names.add((String) group.get("name")), "section repeated: " + group.get("name"));
            sent += ((List<?>) group.get("tiles")).size();
        }
        Set<String> groupNames = new HashSet<>();
        for (AchievementBoard.Tile tile : tiles)
            groupNames.add(tile.group() == null || tile.group().isEmpty() ? "Other" : tile.group());
        assertEquals(groupNames.size(), groups.size());
        assertEquals(tiles.size(), sent);
        // Sections come in AchievementCatalog.SECTIONS order (Game first), as on the wiki page.
        List<String> sentNames = new ArrayList<>();
        for (Map<String, Object> group : groups)
            sentNames.add((String) group.get("name"));
        assertEquals(AchievementCatalog.SECTIONS, sentNames);
    }

    @Test
    void sectionsFollowTheFixedOrderAndUnknownNamesComeLast() {
        List<AchievementBoard.Tile> tiles = List.of(
                tile("a", "Mystery"), tile("b", "Interrupts & Effects"), tile("c", "Game"),
                tile("d", ""), tile("e", "Battle"), tile("f", "Game"));
        List<String> names = new ArrayList<>();
        for (Map<String, Object> group : AchievementsRequestHandler.groups(tiles))
            names.add((String) group.get("name"));
        assertEquals(List.of("Game", "Battle", "Interrupts & Effects", "Mystery", "Other"), names);
        assertEquals(2, ((List<?>) AchievementsRequestHandler.groups(tiles).get(0).get("tiles")).size());
    }

    private static AchievementBoard.Tile tile(String id, String group) {
        return new AchievementBoard.Tile(id, id, "", 1, group, "Generic", "black", 0, null, null, List.of(), false);
    }

    @Test
    void tilesOfOneGroupFromDifferentFilesShareTheirSection() {
        List<AchievementBoard.Tile> tiles = new ArrayList<>(AchievementBoard.tiles(AchievementCatalog.allEntries(), List.of(), "viewer"));
        List<Map<String, Object>> groups = AchievementsRequestHandler.groups(tiles);
        for (Map<String, Object> group : groups) {
            long expected = tiles.stream().filter(t -> group.get("name").equals(t.group() == null || t.group().isEmpty() ? "Other" : t.group())).count();
            assertEquals(expected, ((List<?>) group.get("tiles")).size(), String.valueOf(group.get("name")));
        }
    }
}
