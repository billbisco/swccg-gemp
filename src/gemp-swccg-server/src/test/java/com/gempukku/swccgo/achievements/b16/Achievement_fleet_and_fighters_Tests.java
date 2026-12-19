package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Fleet And Fighters (fleet-and-fighters), Plays, 3 points, Generic.
 * Catalog wording: "You win a battle at a system in which you have both a starfighter and a capital starship, while your
 * Combined Fleet Action or Battle Deployment is on table."
 * Dark: Battle Deployment (9_92) on table; an Imperial-Class Star Destroyer (1_302) and a TIE Fighter (1_304) beat an
 * X-wing (1_146) at Tatooine (1_289). Light: Combined Fleet Action (9_2) on table; a Mon Calamari Star Cruiser (9_79) and
 * an X-wing beat a TIE Fighter at Kashyyyk (2_64). The order makes a side without both kinds there power -2 per starship.
 * Near miss: Dark's Star Destroyer wins alone (no starfighter) with Battle Deployment on table.
 */
public class Achievement_fleet_and_fighters_Tests {
    private static final String ID = "fleet-and-fighters";

    private static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of("kashyyyk", "2_64", "cruiser", "9_79", "cfa", "9_2", "xwing", "1_146", "xwing2", "1_146"),
                Map.of("tatooine", "1_289", "isd", "1_302", "deployment", "9_92", "tie", "1_304", "tie2", "1_304"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        return scn;
    }

    @Test
    public void StarDestroyerAndTieWinningWithBattleDeploymentEarnItForDarkOnly() {
        var scn = ready();
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("deployment"));
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("isd"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        var awards = AchievementRecorder.attach(scn);

        // Star Destroyer 8 + TIE 1 = 9 against the lone X-wing's 3 - 2 = 1: Light owes 8.
        OrdersHarness.darkWinsBattle(scn, tatooine, 8);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void StarCruiserAndXwingWinningWithCombinedFleetActionEarnItForLightOnly() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("cfa"));
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("cruiser"), scn.GetLSCard("xwing2"), scn.GetDSCard("tie2"));
        var awards = AchievementRecorder.attach(scn);

        // Star Cruiser 7 + X-wing 3 = 10 against the lone TIE's 1 - 2 (0): Dark owes 10.
        OrdersHarness.lightWinsBattle(scn, kashyyyk, 10);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AStarDestroyerWinningAloneEarnsNothing() {
        var scn = ready();
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("deployment"));
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("isd"), scn.GetLSCard("xwing"));
        var awards = AchievementRecorder.attach(scn);

        // Star Destroyer 8 - 2 = 6 against the X-wing's 3 - 2 = 1: Light owes 5.
        OrdersHarness.darkWinsBattle(scn, tatooine, 5);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FleetAndFightersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fleet And Fighters", row.name());
        assertEquals("You win a battle at a system in which you have both a starfighter and a capital starship, while your Combined Fleet Action or Battle Deployment is on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }
}
