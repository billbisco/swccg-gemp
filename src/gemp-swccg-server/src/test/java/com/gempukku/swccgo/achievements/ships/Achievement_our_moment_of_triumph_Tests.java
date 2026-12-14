package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Our Moment of Triumph (our-moment-of-triumph), Ships and places, 1 point, Dark Side.
 * Catalog wording: "Your Death Star is blown away."
 * The Death Star system belongs to Dark.
 */
public class Achievement_our_moment_of_triumph_Tests {
    private static final String ID = "our-moment-of-triumph";

    @Test
    public void OurMomentOfTriumphCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Our Moment of Triumph", row.name());
        assertEquals("Your Death Star is blown away.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DeathStarBlownAwayEarnsItForTheOwnerOnly() {
        var scn = AttackRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        AttackRunHarness.runAndBlowAway(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AMissedAttackRunEarnsNothing() {
        var scn = AttackRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);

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
