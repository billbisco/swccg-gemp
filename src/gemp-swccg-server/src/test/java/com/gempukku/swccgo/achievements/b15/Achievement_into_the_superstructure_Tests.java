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
 * Into The Superstructure (into-the-superstructure), Ships and places, 3 points, Dark Side.
 * Catalog wording: "An opponent's starship is lost to movement destiny when leaving your Death Star II sector."
 * Light's Corellian Corvette (1_140, no maneuver) leaves Dark's Death Star II: Coolant Shaft (9_144) for the Death Star II
 * system (9_142, orbiting Endor 8_157). The sector's Light Side text: "When your starship moves from here, draw movement
 * destiny. Add maneuver (if any). If total destiny < 1, starship is lost." The sector is Dark's, so Dark earns it.
 * Near miss: movement destiny 1 and the Corvette survives.
 */
public class Achievement_into_the_superstructure_Tests {
    private static final String ID = "into-the-superstructure";

    @Test
    public void LightsCorvetteLostLeavingTheCoolantShaftEarnsItForDarkOnly() {
        var scn = B15Harness.coolantShaft();
        var awards = AchievementRecorder.attach(scn);

        // Movement destiny 0 + no maneuver = 0 < 1: the Corvette is lost.
        B15Harness.corvetteLeavesTheCoolantShaft(scn, 0);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("corvette").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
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
    public void IntoTheSuperstructureCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Into The Superstructure", row.name());
        assertEquals("An opponent's starship is lost to movement destiny when leaving your Death Star II sector.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
