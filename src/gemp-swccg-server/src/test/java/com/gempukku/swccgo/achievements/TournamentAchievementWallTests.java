package com.gempukku.swccgo.achievements;

import com.gempukku.swccgo.achievements.TournamentAchievementWall.Earner;
import com.gempukku.swccgo.achievements.TournamentAchievementWall.Page;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class TournamentAchievementWallTests {
    @Test
    public void theFirstEarnerIsListedFirstAndARepeatUsesTheEarliestReplay() {
        List<AchievementCatalog.Entry> entries = List.of(
                new AchievementCatalog.Entry("got-him", "Got Him!", "", 1, "Battle", "Generic"));
        List<TournamentEarn> earns = List.of(
                new TournamentEarn(2, "got-him", "gold", 20L, 8, "later", "Challenger League"),
                new TournamentEarn(1, "got-him", "gold", 5L, 3, "first", "Players Championship"),
                new TournamentEarn(1, "got-him", "gold", 9L, 4, "second", "Players Championship"),
                new TournamentEarn(2, "got-him", "gold", 4L, 7, "early", "Challenger League"));
        Page page = TournamentAchievementWall.page(entries, earns, Map.of(1, "Han", 2, "Leia"),
                Set.of("Challenger League"), Map.of(7, 70, 3, 30));

        assertEquals(1, page.rows().size());
        List<Earner> earners = page.rows().get(0).earners();
        assertEquals("Leia", earners.get(0).player());
        assertEquals("~game$early", earners.get(0).replay());
        assertEquals(Integer.valueOf(70), earners.get(0).pairingId());
        assertEquals("Han", earners.get(1).player());
        assertEquals("~game$first", earners.get(1).replay());
        assertEquals(Integer.valueOf(30), earners.get(1).pairingId());
    }

    @Test
    public void challengerPointsCountOnceAndChampionshipEarnsAddNone() {
        List<AchievementCatalog.Entry> entries = List.of(
                new AchievementCatalog.Entry("got-him", "Got Him!", "", 1, "Battle", "Generic"),
                new AchievementCatalog.Entry("tallon-roll", "Tallon Roll", "Do a Tallon Roll.", 3, "Starfighters", "Generic"));
        List<TournamentEarn> earns = List.of(
                new TournamentEarn(1, "got-him", "gold", 1L, 1, "a", "Players Championship"),
                new TournamentEarn(2, "got-him", "gold", 2L, 2, "b", "Challenger League"),
                new TournamentEarn(2, "got-him", "gold", 3L, 3, "c", "Challenger League"),
                new TournamentEarn(2, "tallon-roll", "gold", 4L, 4, "d", "Challenger League"));
        Page page = TournamentAchievementWall.page(entries, earns, Map.of(1, "Han", 2, "Leia"),
                Set.of("Challenger League"), Map.of());

        assertEquals("Do a Tallon Roll.", page.rows().get(1).description());
        assertEquals(1, page.prize().size());
        assertEquals("Leia", page.prize().get(0).player());
        assertEquals(4, page.prize().get(0).points());
        assertEquals("the prize lists what scored, in catalog order", List.of("got-him", "tallon-roll"),
                page.prize().get(0).achievementIds());
        assertNull(TournamentAchievementWall.replay("Han", ""));
    }
}
