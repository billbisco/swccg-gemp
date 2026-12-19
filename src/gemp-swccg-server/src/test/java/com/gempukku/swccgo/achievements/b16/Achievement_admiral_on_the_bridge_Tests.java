package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Admiral On The Bridge (admiral-on-the-bridge), Plays, 1 point, Generic.
 * Catalog wording: "Your admiral deploys aboard your capital starship for 2 less with Capital Support or We're In Attack
 * Position Now."
 * Dark: We're In Attack Position Now (9_96) on table, Admiral Piett (9_98, deploy 4) deploys aboard an Imperial-Class
 * Star Destroyer (1_302) at Tatooine (1_289) for 2. Light: Capital Support (9_1) on table, Admiral Ackbar (9_6, deploy 4)
 * deploys aboard a Mon Calamari Star Cruiser (9_79) at Kashyyyk (2_64) for 2.
 * Near miss: the same Piett deploys aboard the same Star Destroyer with no Admiral's Order on table, for the full 4.
 */
public class Achievement_admiral_on_the_bridge_Tests {
    private static final String ID = "admiral-on-the-bridge";

    private static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of("capitalSupport", "9_1", "ackbar", "9_6", "cruiser", "9_79", "kashyyyk", "2_64"),
                Map.of("attackPosition", "9_96", "piett", "9_98", "isd", "1_302", "tatooine", "1_289"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("isd"));
        scn.MoveCardsToLocation(scn.GetLSCard("kashyyyk"), scn.GetLSCard("cruiser"));
        return scn;
    }

    /** Dark deploys Admiral Piett aboard the Star Destroyer and returns the Force it cost. */
    private static int darkDeploysPiettAboard(VirtualTableScenario scn) {
        PhysicalCardImpl piett = scn.GetDSCard("piett");
        scn.MoveCardsToDSHand(piett);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(4);
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(piett);
        scn.DSChooseCard(scn.GetDSCard("isd"));
        scn.DSChooseOption("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetDSCard("isd"), piett));
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void PiettAboardWithWereInAttackPositionNowEarnsItForDarkOnly() {
        var scn = ready();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("attackPosition"));
        var awards = AchievementRecorder.attach(scn);

        // Admiral: deploy 4 - 2 = 2.
        assertEquals(2, darkDeploysPiettAboard(scn));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AckbarAboardWithCapitalSupportEarnsItForLightOnly() {
        var scn = ready();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("capitalSupport"));
        var awards = AchievementRecorder.attach(scn);

        PhysicalCardImpl ackbar = scn.GetLSCard("ackbar");
        scn.MoveCardsToLSHand(ackbar);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCard(ackbar);
        scn.LSChooseCard(scn.GetLSCard("cruiser"));
        scn.LSChooseOption("Pilot");
        scn.PassAllResponses();

        assertTrue(scn.IsAboard(scn.GetLSCard("cruiser"), ackbar));
        // Admiral: deploy 4 - 2 = 2.
        assertEquals(2, before - scn.GetLSForcePileCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void PiettAboardWithoutAnOrderEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // No order: the full deploy cost of 4.
        assertEquals(4, darkDeploysPiettAboard(scn));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AdmiralOnTheBridgeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Admiral On The Bridge", row.name());
        assertEquals("Your admiral deploys aboard your capital starship for 2 less with Capital Support or We're In Attack Position Now.", row.description());
        assertEquals(1, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }
}
