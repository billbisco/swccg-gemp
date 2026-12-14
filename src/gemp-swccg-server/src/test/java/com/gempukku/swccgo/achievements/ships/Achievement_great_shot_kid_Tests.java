package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Great Shot, Kid (great-shot-kid), Ships and places, 5 points, Light Side.
 * Catalog wording: "You blow away the Death Star."
 * Attack Run is the only way the Death Star is blown away. The Death Star II does not count.
 */
public class Achievement_great_shot_kid_Tests {
    private static final String ID = "great-shot-kid";

    @Test
    public void GreatShotKidCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Great Shot, Kid", row.name());
        assertEquals("You blow away the Death Star.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void AttackRunThatBlowsAwayTheDeathStarEarnsItOnceForLightSideOnly() {
        var scn = AttackRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        AttackRunHarness.runAndBlowAway(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnAttackRunThatTotalsFifteenOrLessEarnsNothing() {
        var scn = AttackRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // 0 + 1 + ability 4 = 5, not more than 15.
        AttackRunHarness.runAndMiss(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BlowingAwayTheDeathStarIIDoesNotEarnIt() {
        var scn = AttackRunHarness.deathStarIIReady();
        var awards = AchievementRecorder.attach(scn);

        var deathStarII = AttackRunHarness.fireAtDeathStarII(scn);

        assertTrue(deathStarII.isBlownAway());
        awards.AssertNobodyEarned(ID);
    }
}
