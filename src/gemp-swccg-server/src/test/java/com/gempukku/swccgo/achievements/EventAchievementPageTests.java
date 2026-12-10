package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class EventAchievementPageTests {
    @Test
    public void sharedUniqueRepeatGoldAndUnearned() {
        List<AchievementCatalog.Entry> entries = List.of(
                new AchievementCatalog.Entry("shared", "Shared", "", 1, "Battle", "Generic"),
                new AchievementCatalog.Entry("unique", "Unique", "", 5, "Game", "Generic"),
                new AchievementCatalog.Entry("missed", "Missed", "", 10, "Game", "Generic"));
        List<EventEarn> earns = List.of(
                new EventEarn(1, "shared", "silver", 10L),
                new EventEarn(1, "shared", "gold", 20L),
                new EventEarn(2, "shared", "silver", 15L),
                new EventEarn(1, "unique", "silver", 30L));

        List<EventAchievementPage.Row> rows = EventAchievementPage.rows(entries, earns, Map.of(1, "Han", 2, "Leia"));

        assertEquals(List.of(
                new EventAchievementPage.Row("unique", "Unique", 5, List.of(
                        new EventAchievementPage.Earner("Han", "silver"))),
                new EventAchievementPage.Row("shared", "Shared", 1, List.of(
                        new EventAchievementPage.Earner("Han", "gold"),
                        new EventAchievementPage.Earner("Leia", "silver")))),
                rows);
    }

    @Test
    public void samePointsSortByName() {
        List<EventAchievementPage.Row> rows = EventAchievementPage.rows(
                List.of(
                        new AchievementCatalog.Entry("beta", "Beta", "", 3, "", ""),
                        new AchievementCatalog.Entry("alpha", "Alpha", "", 3, "", "")),
                List.of(
                        new EventEarn(1, "beta", "silver", 1L),
                        new EventEarn(1, "alpha", "gold", 2L)),
                Map.of(1, "Han"));

        assertEquals("alpha", rows.get(0).id());
        assertEquals("beta", rows.get(1).id());
    }

    @Test
    public void unknownNameSortsAsTheId() {
        Map<Integer, String> names = new HashMap<>();
        names.put(10, "Han");
        names.put(3, " ");
        List<EventAchievementPage.Row> rows = EventAchievementPage.rows(
                List.of(new AchievementCatalog.Entry("shared", "Shared", "", 1, "", "")),
                List.of(
                        new EventEarn(10, "shared", "silver", 1L),
                        new EventEarn(2, "shared", "gold", 2L),
                        new EventEarn(3, "shared", "silver", 3L)),
                names);

        assertEquals(List.of(
                new EventAchievementPage.Earner("2", "gold"),
                new EventAchievementPage.Earner("3", "silver"),
                new EventAchievementPage.Earner("Han", "silver")),
                rows.get(0).earners());
    }
}
