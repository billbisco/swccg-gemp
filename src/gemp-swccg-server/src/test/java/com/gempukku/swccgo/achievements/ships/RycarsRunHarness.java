package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Rycar's Run (4_036), the way the card test plays it: a Y-wing at Kessel. Light deploys a Big One (an asteroid sector
 * related to Kessel), then Rycar's Run on it targeting the Y-wing; X = 2 x 1 asteroid sector = 2. The Y-wing moves to
 * the Big One (Rycar's Run relocates to Kessel), and on Light's next turn back to Kessel, where Light retrieves 2
 * Force. Light's Lost Pile starts with 3 cards.
 */
final class RycarsRunHarness {
    private RycarsRunHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("rycarsRun", "4_036", "kessel", "1_126", "bigOne", "4_082", "ywing", "1_147")),
                new HashMap<>(),
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        var kessel = scn.GetLSCard("kessel");
        scn.MoveCardsToLSHand(scn.GetLSCard("rycarsRun"), scn.GetLSCard("bigOne"));
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, scn.GetLSCard("ywing"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        return scn;
    }

    /** Light deploys the Big One and Rycar's Run on it, then the Y-wing moves to the Big One. */
    static void deployAndReachTheBigOne(VirtualTableScenario scn) {
        var bigOne = scn.GetLSCard("bigOne");
        var ywing = scn.GetLSCard("ywing");
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(bigOne);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("rycarsRun"));
        scn.LSChooseCard(bigOne);
        scn.LSChooseCard(ywing);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(ywing, "sector");
        scn.LSChooseCard(bigOne);
        scn.PassAllResponses();
        // Reached: Rycar's Run relocates to the related system.
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("kessel"), scn.GetLSCard("rycarsRun")));
        scn.DSExpectDecision("Choose Move action");
    }

    /**
     * On Light's next turn the Y-wing returns to Kessel and Light retrieves X = 2 Force. At the end of Light's control
     * phase Dark draws asteroid destiny against the Y-wing at the Big One: 1 is not more than its maneuver 3.
     */
    static void returnToKessel(VirtualTableScenario scn) {
        var ywing = scn.GetLSCard("ywing");
        scn.SkipToDSTurn();
        scn.PrepareDSDestiny(1);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.CardsAtLocation(scn.GetLSCard("bigOne"), ywing));
        scn.LSUseCardAction(scn.GetLSCard("ywing"), "sector");
        scn.LSChooseCard(scn.GetLSCard("kessel"));
        assertEquals(3, scn.GetLSLostPileCount());
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Move action");
        // 3 + Rycar's Run - 2 retrieved = 2.
        assertEquals(2, scn.GetLSLostPileCount());
    }
}
