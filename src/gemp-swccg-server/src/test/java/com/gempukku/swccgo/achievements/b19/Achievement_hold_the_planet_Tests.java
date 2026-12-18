package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Hold The Planet (hold-the-planet), Ships and places group, 3 points, Generic.
 * Catalog wording: "You occupy 5 or more locations related to one system at the same time."
 * <p>
 * Tatooine (Light's 1_127) and Dark's Tatooine sites Mos Eisley (1_295), Cantina (1_290) and Docking Bay 94 (1_291)
 * are put on the table next to Dark's starting Tatooine: Marketplace: five Tatooine locations. Light's Rebel Troopers
 * occupy the four sites and Light deploys an X-wing (permanent pilot, ability 1) to the system; Dark's Stormtroopers
 * occupy the system (a TIE Advanced x1) and three sites and Dark deploys one more Stormtrooper to the last site. A
 * fifth occupied location at another system (Cloud City: Chasm Walkway) does not count.
 */
public class Achievement_hold_the_planet_Tests {
    private static final String ID = "hold-the-planet";

    private static VirtualTableScenario table() {
        return B19Table.open(
                new HashMap<>() {{
                    put("tatooine", "1_127");
                    put("xwing", "1_146");
                    for (int i = 1; i <= 4; i++)
                        put("rebel" + i, "1_28");
                }},
                new HashMap<>() {{
                    put("mosEisley", "1_295");
                    put("cantina", "1_290");
                    put("dockingBay", "1_291");
                    put("tie", "1_303");
                    for (int i = 1; i <= 4; i++)
                        put("trooper" + i, "1_194");
                }});
    }

    @Test
    public void HoldThePlanetCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hold The Planet", row.name());
        assertEquals("You occupy 5 or more locations related to one system at the same time.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DeployingToTheFifthTatooineLocationEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        tatooineOnTable(scn);
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper1"));
        scn.MoveCardsToLocation(scn.GetDSCard("mosEisley"), scn.GetDSCard("trooper2"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("trooper3"));
        var trooper = scn.GetDSCard("trooper4");
        scn.MoveCardsToDSHand(trooper);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);

        scn.DSDeployCardAndPassResponses(trooper, scn.GetDSCard("dockingBay"));

        assertTrue(scn.CardsAtLocation(scn.GetDSCard("dockingBay"), trooper));
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Tatooine", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingToTheTatooineSystemAsTheFifthEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        tatooineOnTable(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel1"));
        scn.MoveCardsToLocation(scn.GetDSCard("mosEisley"), scn.GetLSCard("rebel2"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("rebel3"));
        scn.MoveCardsToLocation(scn.GetDSCard("dockingBay"), scn.GetLSCard("rebel4"));
        var xwing = scn.GetLSCard("xwing");
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLSHand(xwing);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);

        scn.LSDeployCardAndPassResponses(xwing, scn.GetLSCard("tatooine"));

        assertTrue(scn.CardsAtLocation(scn.GetLSCard("tatooine"), xwing));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FourTatooineLocationsAndOneElsewhereDoNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        tatooineOnTable(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel1"));
        scn.MoveCardsToLocation(scn.GetDSCard("mosEisley"), scn.GetLSCard("rebel2"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("rebel3"));
        // Cloud City: Chasm Walkway is a Bespin site.
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rebel4"));
        var xwing = scn.GetLSCard("xwing");
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLSHand(xwing);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);

        scn.LSDeployCardAndPassResponses(xwing, scn.GetLSCard("tatooine"));

        assertTrue(scn.CardsAtLocation(scn.GetLSCard("tatooine"), xwing));
        awards.AssertNobodyEarned(ID);
    }

    /** Tatooine, Mos Eisley, Cantina and Docking Bay 94 join Dark's starting Marketplace. */
    private static void tatooineOnTable(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("mosEisley"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveLocationToTable(scn.GetDSCard("dockingBay"));
    }
}
