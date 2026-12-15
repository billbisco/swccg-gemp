package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Yee-haaa! (yee-haaa), Ships and places, 5 points, Light Side.
 * Catalog wording: "Your piloted starfighter blows away the Death Star II with That Thing's Operational."
 * Luke pilots an X-wing at the Reactor Core and uses That Thing's Operational. The Death Star II is blown away only
 * this way; the Death Star (Attack Run) does not count.
 */
public class Achievement_yee_haaa_Tests {
    private static final String ID = "yee-haaa";

    @Test
    public void YeeHaaaCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Yee-haaa!", row.name());
        assertEquals("Your piloted starfighter blows away the Death Star II with That Thing's Operational.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void LukesXwingBlowingAwayTheDeathStarIIEarnsItForLightOnly() {
        var scn = AttackRunHarness.deathStarIIReady();
        var awards = AchievementRecorder.attach(scn);

        var deathStarII = AttackRunHarness.fireAtDeathStarII(scn);

        assertTrue(deathStarII.isBlownAway());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnAttemptThatTotalsEightEarnsNothing() {
        var scn = AttackRunHarness.deathStarIIReady();
        var awards = AchievementRecorder.attach(scn);

        // 3 + ability 4 + 1 (Reactor Core) = 8, not more than 8.
        DeathStarIIHarness.fireAndMiss(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BlowingAwayTheFirstDeathStarWithAttackRunEarnsNothing() {
        var scn = AttackRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        AttackRunHarness.runAndBlowAway(scn);

        awards.AssertEarned(scn.LS, "great-shot-kid");
        awards.AssertNobodyEarned(ID);
    }
}
