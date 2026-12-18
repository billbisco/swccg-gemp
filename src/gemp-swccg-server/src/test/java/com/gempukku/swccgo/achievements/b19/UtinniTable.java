package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Utinni Effects completed for real.
 * <ul>
 *   <li>Light: Kessel Run (1_52), as the Kessel Run card test plays it. Han pilots Luminous at Hoth (parsec 5);
 *   Light deploys Kessel Run on Kessel (parsec 8) targeting Han, so X = 3. Luminous makes the hyperspeed move to
 *   Kessel (Dark's destiny 1: nothing happens) and, on Light's next turn, back to Hoth: Light retrieves 3 Force and
 *   Kessel Run is lost. Kessel Run is unique, so the next copy is deployed only after the last one is lost.</li>
 *   <li>Dark: Spice Mines Of Kessel (2_125): "Target one captive and one trooper to escort captive. When targets reach
 *   Utinni Effect, retrieve Force equal to captive's forfeit (captive and Utinni Effect lost)." Devastator is at Kessel
 *   with three Stormtroopers aboard, each escorting a captive Rebel Trooper, so the targets are already there when it
 *   deploys.</li>
 * </ul>
 */
final class UtinniTable {
    private UtinniTable() {
    }

    static VirtualTableScenario table() {
        return B19Table.open(
                new HashMap<>() {{
                    put("kesselRun1", "1_52");
                    put("kesselRun2", "1_52");
                    put("kesselRun3", "1_52");
                    put("kessel", "1_126");
                    put("hoth", "3_55");
                    put("luminous", "9_77");
                    put("han", "1_11");
                    put("captive1", "1_28");
                    put("captive2", "1_28");
                    put("captive3", "1_28");
                }},
                new HashMap<>() {{
                    put("spice1", "2_125");
                    put("spice2", "2_125");
                    put("spice3", "2_125");
                    put("kessel", "1_288");
                    put("devastator", "1_301");
                    put("escort1", "1_194");
                    put("escort2", "1_194");
                    put("escort3", "1_194");
                }});
    }

    /** Hoth and Kessel on table, Luminous at Hoth, Han in hand, Light's Lost Pile 4 cards. */
    static void lightReady(VirtualTableScenario scn) {
        var hoth = scn.GetLSCard("hoth");
        scn.MoveCardsToLSHand(scn.GetLSCard("han"));
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(hoth, scn.GetLSCard("luminous"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), scn.GetLSFiller(4));
    }

    /** Light's next turn: Han deploys aboard Luminous as its pilot (first run only), then Kessel Run {@code name}. */
    static void lightDeploysKesselRun(VirtualTableScenario scn, String name, boolean withHan) {
        var run = scn.GetLSCard(name);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLSHand(run);
        scn.SkipToPhase(Phase.DEPLOY);
        if (withHan) {
            scn.LSDeployCard(scn.GetLSCard("han"));
            scn.LSChooseCard(scn.GetLSCard("luminous"));
            scn.LSChoose("Pilot");
            scn.PassAllResponses();
            scn.DSPass();
        }
        scn.LSDeployCard(run);
        scn.LSChooseCard(scn.GetLSCard("kessel"));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertTrue(run.getZone().isInPlay());
    }

    /** Light's move phase: Luminous jumps to Kessel; Dark's destiny is 1, so nothing happens. */
    static void lightReachesKessel(VirtualTableScenario scn) {
        scn.PrepareDSDestiny(1);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(scn.GetLSCard("luminous"), "hyperspeed");
        scn.LSChooseCard(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Move action");
        assertTrue(scn.CardsAtLocation(scn.GetLSCard("kessel"), scn.GetLSCard("luminous")));
    }

    /** Light's next move phase: Luminous returns to Hoth; Light retrieves 3 Force and Kessel Run {@code name} is lost. */
    static void lightReturnsToHoth(VirtualTableScenario scn, String name) {
        scn.DSPass();
        scn.LSPass();
        scn.LSExpectDecision("Choose Draw action");
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(scn.GetLSCard("luminous"), "hyperspeed");
        scn.LSChooseCard(scn.GetLSCard("hoth"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Move action");
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard(name).getZone());
    }

    /** One whole Kessel Run over two of Light's turns. */
    static void lightCompletesKesselRun(VirtualTableScenario scn, String name, boolean withHan) {
        lightDeploysKesselRun(scn, name, withHan);
        lightReachesKessel(scn);
        lightReturnsToHoth(scn, name);
    }

    /** Dark's next deploy phase, for the next Spice Mines Of Kessel. */
    static void darkNextDeployPhase(VirtualTableScenario scn) {
        scn.SkipToDSTurn(Phase.DEPLOY);
    }

    /** Kessel at Dark's side, Devastator there with three Stormtroopers aboard, each escorting a Rebel Trooper. */
    static void darkReady(VirtualTableScenario scn) {
        var kessel = scn.GetDSCard("kessel");
        var devastator = scn.GetDSCard("devastator");
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, devastator);
        for (int i = 1; i <= 3; i++) {
            scn.BoardAsPassenger(devastator, scn.GetDSCard("escort" + i));
            scn.CaptureCardWith(scn.GetDSCard("escort" + i), scn.GetLSCard("captive" + i));
        }
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4),
                scn.GetDSFiller(5), scn.GetDSFiller(6));
        scn.MoveCardsToDSHand(scn.GetDSCard("spice1"), scn.GetDSCard("spice2"), scn.GetDSCard("spice3"));
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    /**
     * Dark deploys Spice Mines Of Kessel {@code n} on Kessel targeting captive {@code n} and its escort; the targets
     * are there, so it is completed at once: Dark retrieves the captive's forfeit, and captive and Effect are lost.
     * Light passes after. GEMP offers the next copy only from Dark's next turn on.
     */
    static void darkCompletesSpiceMines(VirtualTableScenario scn, int n) {
        var spice = scn.GetDSCard("spice" + n);
        var captive = scn.GetLSCard("captive" + n);
        scn.DSDeployCard(spice);
        scn.DSChooseCard(scn.GetDSCard("kessel"));
        scn.DSChooseCard(captive);
        scn.DSChooseCard(scn.GetDSCard("escort" + n));
        scn.PassAllResponses();
        assertFalse(spice.getZone().isInPlay());
        assertFalse(captive.getZone().isInPlay());
        scn.LSPass();
    }
}
