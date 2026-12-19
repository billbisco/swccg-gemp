package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Victory Fleet (victory-fleet), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You win a battle at a system in which 2 or more of your Victory-class Star Destroyers participate."
 * Dark's two Victory-Class Star Destroyers (2_155) beat an X-wing (1_146) at Kashyyyk (2_64).
 * Near miss: one Victory-Class and one Imperial-Class Star Destroyer (1_302) win instead.
 */
public class Achievement_victory_fleet_Tests {
    private static final String ID = "victory-fleet";

    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146"),
                Map.of("vsd1", "2_155", "vsd2", "2_155", "isd", "1_302"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        return scn;
    }

    @Test
    public void TwoVictoryClassStarDestroyersWinningAtKashyyykEarnItForDarkOnly() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("vsd1"), scn.GetDSCard("vsd2"), scn.GetLSCard("xwing"));
        var awards = AchievementRecorder.attach(scn);

        // Victory-Class Star Destroyer 6 + 6 = 12 against the X-wing's 3: Light owes 9.
        FleetHarness.darkWinsBattle(scn, kashyyyk, 9);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void OneVictoryClassAndOneImperialClassWinningEarnNothing() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("vsd1"), scn.GetDSCard("isd"), scn.GetLSCard("xwing"));
        var awards = AchievementRecorder.attach(scn);

        // Victory-Class 6 + Imperial-Class 8 = 14 against the X-wing's 3: Light owes 11.
        FleetHarness.darkWinsBattle(scn, kashyyyk, 11);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void VictoryFleetCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Victory Fleet", row.name());
        assertEquals("You win a battle at a system in which 2 or more of your Victory-class Star Destroyers participate.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
