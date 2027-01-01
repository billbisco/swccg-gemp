package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * The Imperial Starfleet (the-imperial-starfleet), Ships and places, 5 points, Dark Side.
 * Catalog wording: "You have 5 or more Star Destroyers on table at once."
 * Dark has four Imperial-Class Star Destroyers (1_302) on table at Kashyyyk (2_64) and deploys a fifth.
 * Near miss: with three on table, Dark deploys a fourth.
 */
public class Achievement_the_imperial_starfleet_Tests {
    private static final String ID = "the-imperial-starfleet";

    /** Kashyyyk (2_64) and Kessel (1_288) are on table; Dark has three Imperial-Class Star Destroyers (1_302) there. */
    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64"),
                Map.of("kessel", "1_288", "isd1", "1_302", "isd2", "1_302", "isd3", "1_302", "isd4", "1_302", "isd5", "1_302"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kashyyyk"), scn.GetDSCard("isd1"), scn.GetDSCard("isd2"), scn.GetDSCard("isd3"));
        return scn;
    }

    @Test
    public void DeployingAFifthStarDestroyerEarnsItForDarkOnly() {
        var scn = ready();
        scn.MoveCardsToLocation(scn.GetLSCard("kashyyyk"), scn.GetDSCard("isd4"));
        var awards = AchievementRecorder.attach(scn);

        // Imperial-Class Star Destroyer deploys for 8: five on table.
        FleetHarness.darkDeploys(scn, scn.GetDSCard("isd5"), scn.GetLSCard("kashyyyk"), 8);

        assertEquals(scn.GetLSCard("kashyyyk"), scn.GetDSCard("isd5").getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingAFourthStarDestroyerEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Four on table.
        FleetHarness.darkDeploys(scn, scn.GetDSCard("isd4"), scn.GetLSCard("kashyyyk"), 8);

        assertEquals(scn.GetLSCard("kashyyyk"), scn.GetDSCard("isd4").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TheImperialStarfleetCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Imperial Starfleet", row.name());
        assertEquals("You have 5 or more Star Destroyers on table at once.", row.description());
        assertEquals(5, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
