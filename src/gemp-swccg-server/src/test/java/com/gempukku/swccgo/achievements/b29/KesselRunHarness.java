package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Kessel Run (1_052), the way the card test plays it: Han (a smuggler) pilots Luminous at Hoth (parsec 5). Light
 * deploys Kessel Run on Kessel (parsec 8) targeting Han, so X = 8 - 5 = 3. Luminous makes the hyperspeed move to
 * Kessel, where Dark draws destiny (0: the starship is lost), and on Light's next turn back to Hoth, where Light
 * retrieves 3 Force. Light's Lost Pile starts with 4 cards. Copied from the ships package, with LE-BO2D9 (10_9) added to Light's cards.
 */
final class KesselRunHarness {
    private KesselRunHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("kesselRun", "1_052", "kessel", "1_126", "luminous", "9_077",
                        "hoth", "3_055", "han", "1_011", "leebo", "10_9")),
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
        var hoth = scn.GetLSCard("hoth");
        scn.MoveCardsToLSHand(scn.GetLSCard("kesselRun"), scn.GetLSCard("han"));
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(hoth, scn.GetLSCard("luminous"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), scn.GetLSFiller(4));
        return scn;
    }

    /** Light deploys Han as Luminous's pilot, then Kessel Run on Kessel targeting Han. */
    static void deployRun(VirtualTableScenario scn) {
        var luminous = scn.GetLSCard("luminous");
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("han"));
        scn.LSChooseCard(luminous);
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("kesselRun"));
        scn.LSChooseCard(scn.GetLSCard("kessel"));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
    }

    /** Light's move phase: Luminous makes the hyperspeed move to Kessel and Dark draws {@code destiny}. */
    static void reachKessel(VirtualTableScenario scn, int destiny) {
        scn.PrepareDSDestiny(destiny);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(scn.GetLSCard("luminous"), "hyperspeed");
        scn.LSChooseCard(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
    }

    /** Destiny 1 at Kessel: nothing happens, and Luminous stays at Kessel. */
    static void reachKesselSafely(VirtualTableScenario scn) {
        reachKessel(scn, 1);
        scn.DSExpectDecision("Choose Move action");
        assertTrue(scn.CardsAtLocation(scn.GetLSCard("kessel"), scn.GetLSCard("luminous")));
    }

    /** Destiny 0 at Kessel: Luminous is lost, with Han aboard. Light picks the Lost Pile order. */
    static void loseTheShipAtKessel(VirtualTableScenario scn) {
        reachKessel(scn, 0);
        scn.LSExpectDecision("Lost Pile");
        scn.PlayerDecided(scn.LS, scn.GetADParam(scn.LS, "cardId")[0]);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Move action");
        assertEquals(Zone.LOST_PILE, scn.GetLSCard("luminous").getZone());
    }

    /** On Light's next turn Luminous returns to Hoth and Light retrieves X = 3 Force. Kessel Run is then lost. */
    static void returnToHoth(VirtualTableScenario scn) {
        // Both pass to end the move phase.
        scn.DSPass();
        scn.LSPass();
        scn.LSExpectDecision("Choose Draw action");
        scn.SkipToLSTurn(Phase.MOVE);
        assertEquals(4, scn.GetLSLostPileCount());
        scn.LSUseCardAction(scn.GetLSCard("luminous"), "hyperspeed");
        scn.LSChooseCard(scn.GetLSCard("hoth"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Move action");
        // 4 - 3 retrieved + Kessel Run itself = 2.
        assertEquals(2, scn.GetLSLostPileCount());
    }
}
