package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Katana Fleet (katana-fleet), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You win a battle at a system in which your Dreadnaught-Class Heavy Cruiser participates."
 * Dark's Dreadnaught-Class Heavy Cruiser (106_13) beats an X-wing (1_146) at Kashyyyk (2_64).
 * Near miss: a Victory-Class Star Destroyer (2_155) wins instead.
 */
public class Achievement_katana_fleet_Tests {
    private static final String ID = "katana-fleet";

    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146"),
                Map.of("dreadnaught", "106_13", "vsd", "2_155"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        return scn;
    }

    @Test
    public void TheDreadnaughtWinningAtKashyyykEarnsItForDarkOnly() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("dreadnaught"), scn.GetLSCard("xwing"));
        var awards = AchievementRecorder.attach(scn);

        // Dreadnaught-Class Heavy Cruiser 5 against the X-wing's 3: Light owes 2.
        FleetHarness.darkWinsBattle(scn, kashyyyk, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AVictoryClassStarDestroyerWinningEarnsNothing() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("vsd"), scn.GetLSCard("xwing"));
        var awards = AchievementRecorder.attach(scn);

        // Victory-Class Star Destroyer 6 against the X-wing's 3: Light owes 3.
        FleetHarness.darkWinsBattle(scn, kashyyyk, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void KatanaFleetCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Katana Fleet", row.name());
        assertEquals("You win a battle at a system in which your Dreadnaught-Class Heavy Cruiser participates.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
