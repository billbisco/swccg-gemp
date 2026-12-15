package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Fully Armed and Operational (fully-armed-and-operational), Ships and places, 1 point, Dark Side.
 * Catalog wording: "An opponent blows away your Death Star II."
 * The mirror of Yee-haaa!: the Death Star II's owner earns it when That Thing's Operational blows it away.
 */
public class Achievement_fully_armed_and_operational_Tests {
    private static final String ID = "fully-armed-and-operational";

    @Test
    public void FullyArmedAndOperationalCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fully Armed and Operational", row.name());
        assertEquals("An opponent blows away your Death Star II.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TheDeathStarIIBlownAwayEarnsItForDarkOnly() {
        var scn = AttackRunHarness.deathStarIIReady();
        var awards = AchievementRecorder.attach(scn);

        var deathStarII = AttackRunHarness.fireAtDeathStarII(scn);

        assertTrue(deathStarII.isBlownAway());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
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
    public void TheFirstDeathStarBlownAwayEarnsNothing() {
        var scn = AttackRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        AttackRunHarness.runAndBlowAway(scn);

        awards.AssertEarned(scn.DS, "our-moment-of-triumph");
        awards.AssertNobodyEarned(ID);
    }
}
