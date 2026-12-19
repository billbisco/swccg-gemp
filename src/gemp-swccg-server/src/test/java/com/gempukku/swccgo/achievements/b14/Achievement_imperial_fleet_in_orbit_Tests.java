package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Imperial Fleet In Orbit (imperial-fleet-in-orbit), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more Star Destroyers at the same system."
 * Dark has two Imperial-Class Star Destroyers (1_302) at Kashyyyk (2_64) and deploys a third there.
 * Near miss: the second Star Destroyer is at Kessel (1_288), so after the deploy only two are at Kashyyyk.
 */
public class Achievement_imperial_fleet_in_orbit_Tests {
    private static final String ID = "imperial-fleet-in-orbit";

    /** Kashyyyk (2_64) and Kessel (1_288) are on table; Dark has one Imperial-Class Star Destroyer (1_302) at Kashyyyk. */
    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64"),
                Map.of("kessel", "1_288", "isd1", "1_302", "isd2", "1_302", "isd3", "1_302"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kashyyyk"), scn.GetDSCard("isd1"));
        return scn;
    }

    @Test
    public void DeployingAThirdStarDestroyerToKashyyykEarnsItForDarkOnly() {
        var scn = ready();
        scn.MoveCardsToLocation(scn.GetLSCard("kashyyyk"), scn.GetDSCard("isd2"));
        var awards = AchievementRecorder.attach(scn);

        // Imperial-Class Star Destroyer deploys for 8.
        FleetHarness.darkDeploys(scn, scn.GetDSCard("isd3"), scn.GetLSCard("kashyyyk"), 8);

        assertEquals(scn.GetLSCard("kashyyyk"), scn.GetDSCard("isd3").getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeStarDestroyersSplitOverTwoSystemsEarnNothing() {
        var scn = ready();
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("isd2"));
        var awards = AchievementRecorder.attach(scn);

        // The third deploys to Kashyyyk too, but the second is at Kessel: 2 at Kashyyyk, 1 at Kessel.
        FleetHarness.darkDeploys(scn, scn.GetDSCard("isd3"), scn.GetLSCard("kashyyyk"), 8);

        assertEquals(scn.GetLSCard("kashyyyk"), scn.GetDSCard("isd3").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ImperialFleetInOrbitCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Imperial Fleet In Orbit", row.name());
        assertEquals("You have 3 or more Star Destroyers at the same system.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
