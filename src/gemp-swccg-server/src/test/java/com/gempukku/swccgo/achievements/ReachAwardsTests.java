package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ReachAwardsTests {
    @Test
    public void theNinthCanceledDrainEarnsEightDrains() {
        assertTrue(ReachAwards.drainsCanceled("Luke", 8).isEmpty());
        List<EarnedAchievement> ninth = ReachAwards.drainsCanceled("Luke", 9);
        assertEquals(1, ninth.size());
        assertEquals(ReachAwards.EIGHT_DRAINS, ninth.get(0).achievementId());
    }

    @Test
    public void aSuccessfulTallonRollAwardsBothPlayers() {
        List<EarnedAchievement> awards = ReachAwards.tallon("Vader", "Luke");
        assertEquals(ReachAwards.TALLON, awards.get(0).achievementId());
        assertEquals("Vader", awards.get(0).playerId());
        assertEquals(ReachAwards.RIGHT_BEHIND, awards.get(1).achievementId());
        assertEquals("Luke", awards.get(1).playerId());
    }

    @Test
    public void catalogCarriesTheNewRows() {
        assertEquals(5, AchievementCatalog.points(ReachAwards.EIGHT_DRAINS));
        assertEquals(5, AchievementCatalog.points(ReachAwards.TWENTY_POWER));
        assertEquals(3, AchievementCatalog.points(ReachAwards.LANDSPEED));
        assertEquals(3, AchievementCatalog.points(ReachAwards.TOURIST));
        assertEquals(3, AchievementCatalog.points(ReachAwards.TALLON));
        assertEquals(1, AchievementCatalog.points(ReachAwards.RIGHT_BEHIND));
        assertEquals(3, AchievementCatalog.points(ReachAwards.TRAMPLE));
        assertEquals(3, AchievementCatalog.points(ReachAwards.OBI_WAN));
        assertEquals("You finish 10 or more games in a season.", AchievementCatalog.entries().stream()
                .filter(entry -> "ten-games".equals(entry.id()))
                .findFirst().orElseThrow().description());
    }
}
