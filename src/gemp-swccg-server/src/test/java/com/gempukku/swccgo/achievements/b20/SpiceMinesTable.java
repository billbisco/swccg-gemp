package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Spice Mines Of Kessel (2_125, Dark Utinni Effect): "Deploy on Kessel system (may not be moved). Target one captive and
 * one trooper to escort captive. When targets reach Utinni Effect, retrieve Force equal to captive's forfeit (captive
 * and Utinni Effect lost)."
 * <p>
 * A Stormtrooper (Dark's filler) escorts a captive Rebel Trooper (1_28, forfeit 2) aboard Vader's Personal Shuttle
 * (7_309, permanent pilot) at Tatooine (1_289, parsec 7). Spice Mines Of Kessel deploys on Kessel (1_288, parsec 8) in
 * Dark's deploy phase; in the move phase the shuttle makes the hyperspeed jump to Kessel. 5 filler cards are in Dark's
 * Lost Pile.
 */
final class SpiceMinesTable {
    private SpiceMinesTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("spice", "2_125");
                    put("kessel", "1_288");
                    put("tatooine", "1_289");
                    put("shuttle", "7_309");
                }},
                20, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** The table above; Dark deploys Spice Mines Of Kessel targeting the captive and its escort. Ends in Dark's deploy phase. */
    static void deploySpiceMines(VirtualTableScenario scn) {
        var kessel = scn.GetDSCard("kessel");
        var tatooine = scn.GetDSCard("tatooine");
        var shuttle = scn.GetDSCard("shuttle");
        var escort = scn.GetDSFiller(1);
        var rebel = scn.GetLSCard("rebel");
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(tatooine, shuttle);
        scn.BoardAsPassenger(shuttle, escort);
        scn.CaptureCardWith(escort, rebel);
        for (int i = 21; i <= 25; i++)
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(i));
        scn.MoveCardsToDSHand(scn.GetDSCard("spice"));

        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(4);
        scn.DSPlayCard(scn.GetDSCard("spice"));
        scn.DSChooseCard(kessel);
        scn.DSChooseCard(rebel);
        scn.DSChooseCard(escort);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(kessel, scn.GetDSCard("spice")));
    }

    /** In Dark's move phase the shuttle jumps from Tatooine to Kessel: the targets reach the Utinni Effect. */
    static void reachKessel(VirtualTableScenario scn) {
        var kessel = scn.GetDSCard("kessel");
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(scn.GetDSCard("shuttle"), "hyperspeed");
        scn.DSChooseCard(kessel);
        scn.PassAllResponses();
        assertTrue(scn.CardsAtLocation(kessel, scn.GetDSCard("shuttle")));
        // The captive's forfeit, 2, comes back; the captive and the Effect are lost.
        assertEquals(5 - 2 + 1, scn.GetDSLostPileCount());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("rebel").getZone());
    }
}
