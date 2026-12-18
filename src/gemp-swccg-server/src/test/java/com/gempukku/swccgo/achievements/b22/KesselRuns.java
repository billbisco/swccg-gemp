package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Two Kessel Runs (1_052) in one game, played as the Kessel Run card test and the Ships group's KesselRunHarness play
 * one: Han (a smuggler) pilots Luminous at Hoth (parsec 5). Light deploys Kessel Run on Kessel (parsec 8) targeting
 * Han, so X = 8 - 5 = 3. Luminous makes the hyperspeed move to Kessel, where Dark draws destiny (1: nothing
 * happens), and on Light's next turn back to Hoth, where the run is completed: Light retrieves up to 3 Force and the
 * Kessel Run is lost. Kessel Run is unique, so the second copy is deployed on the turn after that.
 * Light's Lost Pile starts with 4 cards.
 */
final class KesselRuns {
    private KesselRuns() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("kesselRun", "1_052", "kesselRun2", "1_052", "kessel", "1_126",
                        "luminous", "9_077", "hoth", "3_055", "han", "1_011")),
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
        scn.MoveCardsToLSHand(scn.GetLSCard("kesselRun"), scn.GetLSCard("kesselRun2"), scn.GetLSCard("han"));
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(hoth, scn.GetLSCard("luminous"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), scn.GetLSFiller(4));
        return scn;
    }

    /** Light's first deploy phase: Han deploys as Luminous's pilot, then the first Kessel Run on Kessel targeting Han. */
    static void deployFirstRun(VirtualTableScenario scn) {
        var luminous = scn.GetLSCard("luminous");
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("han"));
        scn.LSChooseCard(luminous);
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        scn.DSPass();
        deployRun(scn, "kesselRun");
    }

    /** Light's next deploy phase: the second Kessel Run on Kessel targeting Han, back at Hoth. */
    static void deploySecondRun(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.DEPLOY);
        deployRun(scn, "kesselRun2");
    }

    private static void deployRun(VirtualTableScenario scn, String run) {
        scn.LSDeployCard(scn.GetLSCard(run));
        scn.LSChooseCard(scn.GetLSCard("kessel"));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
    }

    /** Light's move phase: Luminous makes the hyperspeed move to Kessel and Dark draws destiny 1: nothing happens. */
    static void reachKessel(VirtualTableScenario scn) {
        scn.PrepareDSDestiny(1);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(scn.GetLSCard("luminous"), "hyperspeed");
        scn.LSChooseCard(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Move action");
        assertTrue(scn.CardsAtLocation(scn.GetLSCard("kessel"), scn.GetLSCard("luminous")));
    }

    /** On Light's next turn Luminous returns to Hoth: the run is completed, Light retrieves, and the run is lost. */
    static void returnToHoth(VirtualTableScenario scn, String run) {
        // Both pass to end the move phase.
        scn.DSPass();
        scn.LSPass();
        scn.LSExpectDecision("Choose Draw action");
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(scn.GetLSCard("luminous"), "hyperspeed");
        scn.LSChooseCard(scn.GetLSCard("hoth"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Move action");
        assertTrue(scn.CardsAtLocation(scn.GetLSCard("hoth"), scn.GetLSCard("luminous")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard(run)));
    }

    /** The first run, completed: 4 - 3 retrieved + the Kessel Run itself = 2 cards in the Lost Pile. */
    static void firstRun(VirtualTableScenario scn) {
        deployFirstRun(scn);
        reachKessel(scn);
        returnToHoth(scn, "kesselRun");
        assertEquals(2, scn.GetLSLostPileCount());
    }
}
