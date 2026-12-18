package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Combined Operations (combined-operations), Battle, 3 points, Generic.
 * Catalog wording: "You win a battle at a site related to a system you occupy while your Battle Deployment or
 * Combined Fleet Action is on table."
 * <p>
 * The battles are at Tatooine: Marketplace (related to the Tatooine system) without battle destiny. The winner's
 * Admiral's Order is on table, and the winner's starship is alone at Tatooine, so the winner occupies it.
 */
public class Achievement_combined_operations_Tests {
    private static final String ID = "combined-operations";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("tatooine", "1_127");   // Tatooine system
                    put("cfa", "9_2");          // Combined Fleet Action
                    put("corvette", "1_140");   // Corellian Corvette
                    put("rebel", "1_28");       // Rebel Trooper, power 1
                    put("rebel2", "1_28");
                }},
                new HashMap<>() {{
                    put("deployment", "9_92");  // Battle Deployment
                    put("devastator", "1_301");
                    put("trooper", "1_194");    // Stormtrooper, power 1
                    put("trooper2", "1_194");
                }});
    }

    @Test
    public void CombinedOperationsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Combined Operations", row.name());
        assertEquals("You win a battle at a site related to a system you occupy while your Battle Deployment or Combined Fleet Action is on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void BattleDeploymentWithDevastatorOverTatooineEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var tatooine = scn.GetLSCard("tatooine");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("deployment"));
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("devastator"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"), scn.GetLSCard("rebel"));

        // 2, +1 from the Tatooine system for Devastator there, against 1: Light owes 2.
        B09Table.darkBattlesAndWins(scn, site, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void CombinedFleetActionWithACorvetteOverTatooineEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var tatooine = scn.GetLSCard("tatooine");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("cfa"));
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("corvette"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"), scn.GetLSCard("rebel2"), scn.GetDSCard("trooper"));

        // 2, +1 from the Tatooine system for the Corvette there, against 1: Dark owes 2.
        B09Table.lightBattlesAndWins(scn, site, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BattleDeploymentWithTatooineUnoccupiedDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var tatooine = scn.GetLSCard("tatooine");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("deployment"));
        // Devastator stays off table: Dark does not occupy the Tatooine system.
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"), scn.GetLSCard("rebel"));

        // 2 against 1: Light owes 1.
        B09Table.darkBattlesAndWins(scn, site, 1);

        awards.AssertNobodyEarned(ID);
    }
}
