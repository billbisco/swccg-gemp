package com.gempukku.swccgo.achievements.b15;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Lost In The Superstructure (lost-in-the-superstructure), Ships and places, 1 points, Light Side.
 * Catalog wording: "Your starship is lost to movement destiny when leaving a Death Star II sector."
 * The inverse of Into The Superstructure: Light's Corellian Corvette (1_140, no maneuver) is lost to the movement destiny
 * of Dark's Death Star II: Coolant Shaft (9_144) as it moves to the Death Star II system (9_142), so Light earns it.
 * Near miss: movement destiny 1 and the Corvette survives.
 */
public class Achievement_lost_in_the_superstructure_Tests {
    private static final String ID = "lost-in-the-superstructure";

    @Test
    public void YourCorvetteLostLeavingTheCoolantShaftEarnsItForLightOnly() {
        var scn = B15Harness.coolantShaft();
        var awards = AchievementRecorder.attach(scn);

        // Movement destiny 0 + no maneuver = 0 < 1: the Corvette is lost.
        B15Harness.corvetteLeavesTheCoolantShaft(scn, 0);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("corvette").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheCorvetteSurvivingTheMoveEarnsNothing() {
        var scn = B15Harness.coolantShaft();
        var awards = AchievementRecorder.attach(scn);

        // Movement destiny 1 is not < 1: the Corvette arrives at the Death Star II system.
        B15Harness.corvetteLeavesTheCoolantShaft(scn, 1);

        assertEquals(scn.GetDSCard("deathStarII"), scn.GetLSCard("corvette").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LostInTheSuperstructureCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Lost In The Superstructure", row.name());
        assertEquals("Your starship is lost to movement destiny when leaving a Death Star II sector.", row.description());
        assertEquals(1, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
