package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Stay On Target (stay-on-target), Ships and places, 3 points, Generic.
 * Catalog wording: "You make an Attack Run."
 * Making the run is enough: it counts whether the Death Star is blown away, the run misses, or the lead starfighter
 * is shot down. Attack Run is a Light Side Epic Event, so only Light can make one.
 */
public class Achievement_stay_on_target_Tests {
    private static final String ID = "stay-on-target";

    @Test
    public void StayOnTargetCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Stay On Target", row.name());
        assertEquals("You make an Attack Run.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void AnAttackRunThatBlowsAwayTheDeathStarEarnsItForLightOnly() {
        var scn = AttackRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        AttackRunHarness.runAndBlowAway(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnAttackRunThatMissesStillEarnsIt() {
        var scn = AttackRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // 0 + 1 + ability 4 = 5, not more than 15.
        AttackRunHarness.runAndMiss(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnAttackRunWhoseLeadIsShotDownStillEarnsIt() {
        var scn = TrenchHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        TrenchHarness.tieShootsDownTheLead(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BlowingAwayTheDeathStarIIWithThatThingsOperationalIsNotAnAttackRun() {
        var scn = AttackRunHarness.deathStarIIReady();
        var awards = AchievementRecorder.attach(scn);

        var deathStarII = AttackRunHarness.fireAtDeathStarII(scn);

        assertTrue(deathStarII.isBlownAway());
        awards.AssertNobodyEarned(ID);
    }
}
