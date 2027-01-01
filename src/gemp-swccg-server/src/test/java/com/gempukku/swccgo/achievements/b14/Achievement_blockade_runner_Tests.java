package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Blockade Runner (blockade-runner), Ships and places, 3 points, Light Side.
 * Catalog wording: "You win a battle at a system in which 2 or more of your Corellian corvettes participate."
 * Light's two Corellian Corvettes (1_140) beat a TIE Fighter (1_304) at Kashyyyk (2_64).
 * Near miss: one Corellian Corvette and an X-wing (1_146) win instead.
 */
public class Achievement_blockade_runner_Tests {
    private static final String ID = "blockade-runner";

    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64", "corvette1", "1_140", "corvette2", "1_140", "xwing", "1_146"),
                Map.of("tie", "1_304"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        return scn;
    }

    @Test
    public void TwoCorvettesWinningAtKashyyykEarnItForLightOnly() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("corvette1"), scn.GetLSCard("corvette2"), scn.GetDSCard("tie"));
        var awards = AchievementRecorder.attach(scn);

        // Corellian Corvette 5 + 5 = 10 against the TIE Fighter's 1: Dark owes 9.
        FleetHarness.lightWinsBattle(scn, kashyyyk, 9);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void OneCorvetteAndAnXwingWinningEarnNothing() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("corvette1"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        var awards = AchievementRecorder.attach(scn);

        // Corellian Corvette 5 + X-wing 3 = 8 against the TIE Fighter's 1: Dark owes 7.
        FleetHarness.lightWinsBattle(scn, kashyyyk, 7);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BlockadeRunnerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Blockade Runner", row.name());
        assertEquals("You win a battle at a system in which 2 or more of your Corellian corvettes participate.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
