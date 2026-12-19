package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Every catalog row (retired ones included) sits in one of the 17 sections; see achievement-tests/DESIGN.md. */
public class AchievementSectionsTests {
    @Test
    public void thereAreSeventeenDistinctSections() {
        assertEquals(17, AchievementCatalog.SECTIONS.size());
        assertEquals(17, new HashSet<>(AchievementCatalog.SECTIONS).size());
        assertEquals("Game", AchievementCatalog.SECTIONS.get(0));
        assertEquals("Interrupts & Effects", AchievementCatalog.SECTIONS.get(16));
    }

    @Test
    public void everyCatalogRowIsInAKnownSection() {
        List<String> stray = AchievementCatalog.allEntries().stream()
                .filter(entry -> !AchievementCatalog.SECTIONS.contains(entry.group()))
                .map(entry -> entry.id() + " -> \"" + entry.group() + "\"")
                .collect(Collectors.toList());
        assertTrue("rows outside the 17 sections: " + stray, stray.isEmpty());
    }

    @Test
    public void everySectionHasLiveRows() {
        for (String section : AchievementCatalog.SECTIONS)
            assertTrue(section, AchievementCatalog.entries().stream().anyMatch(entry -> section.equals(entry.group())));
    }
}
