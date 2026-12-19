package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Prepare For My Arrival (prepare-for-my-arrival), Plays, 3 points, Dark Side.
 * Catalog wording: "You deploy Alert My Star Destroyer! on your admiral, moff or Dark Jedi who just shuttled aboard your
 * Star Destroyer."
 * Admiral Chiraneau (9_97) shuttles from Tatooine: Marketplace up to Dark's Imperial-Class Star Destroyer (1_302) at
 * Tatooine (1_289), and Dark deploys Alert My Star Destroyer! (7_220) on him.
 * Near miss: Dark deploys the Virtual Alert My Star Destroyer! (208_38), which deploys on table, not on a character.
 */
public class Achievement_prepare_for_my_arrival_Tests {
    private static final String ID = "prepare-for-my-arrival";

    private static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of(),
                Map.of("tatooine", "1_289", "isd", "1_302", "chiraneau", "9_97", "alert", "7_220", "virtualAlert", "208_38"));
        scn.StartGame();
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("isd"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("chiraneau"));
        return scn;
    }

    @Test
    public void AlertOnTheAdmiralWhoJustShuttledAboardEarnsItForDarkOnly() {
        var scn = ready();
        var alert = scn.GetDSCard("alert");
        var chiraneau = scn.GetDSCard("chiraneau");
        scn.MoveCardsToDSHand(alert);
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSActivateForceCheat(6);
        scn.DSUseCardAction(chiraneau, "Shuttle");
        scn.DSChooseCard(scn.GetDSCard("isd"));
        scn.DSChooseOption("Passenger");
        scn.PassResponses("Use 1 Force");
        scn.PassResponses("SHUTTLING");
        scn.LSExpectDecision("SHUTTLED - Optional responses");
        scn.LSPass();
        scn.DSExpectDecision("Shuttled");
        scn.DSPlayCard(alert);
        scn.DSChooseCard(chiraneau);
        scn.PassAllResponses();

        assertTrue(scn.IsAboard(scn.GetDSCard("isd"), chiraneau));
        assertTrue(scn.IsAttachedTo(chiraneau, alert));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheVirtualAlertDeployedOnTableEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        OrdersHarness.darkDeploysOnTable(scn, scn.GetDSCard("virtualAlert"));

        assertEquals(Zone.SIDE_OF_TABLE, scn.GetDSCard("virtualAlert").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void PrepareForMyArrivalCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Prepare For My Arrival", row.name());
        assertEquals("You deploy Alert My Star Destroyer! on your admiral, moff or Dark Jedi who just shuttled aboard your Star Destroyer.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
