package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * Battles canceled or ended early with the row's cards.
 * <ul>
 *   <li>It's A Trap! (5_55, Light Interrupt): "LOST: Use 3 Force to cancel any battle just initiated at a site."</li>
 *   <li>Chief Retwin (5_93, Dark): "May use 3 Force to 'hide' (be excluded) from a battle." Alone in the battle, his
 *   hiding leaves Dark's side with no cards, so the battle ends before the damage segment.</li>
 *   <li>Hyper Escape (1_88, Light Interrupt): "If a battle was just initiated at any system or sector, move all your
 *   starships and vehicles there away." Played on Light's own battle at Dantooine, its X-wing leaves.</li>
 * </ul>
 * Light's filler is Rebel Trooper, Dark's is Stormtrooper (power 1 each).
 */
final class FeintTable {
    private FeintTable() {
    }

    static VirtualTableScenario ground() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trap", "5_55");
                }},
                new HashMap<>() {{
                    put("retwin", "5_93");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Space: Tibrin (Light's start) and Dantooine (Dark's start); an X-wing and a TIE Fighter. */
    static VirtualTableScenario space() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("hyper", "1_88");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                30, 30,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /**
     * Light's first turn: Rebel Trooper 1 and Stormtrooper 1 at the Chasm Walkway. Light initiates a battle there,
     * Dark passes on the "battle just initiated" window, and Light plays It's A Trap! (3 Force) to cancel it.
     */
    static void lightCancelsItsOwnBattle(VirtualTableScenario scn) {
        var site = scn.GetLSStartingLocation();
        var trap = scn.GetLSCard("trap");
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.MoveCardsToLSHand(trap);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSExpectDecision("Battle just initiated");
        scn.LSPlayCard(trap);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(Zone.TOP_OF_LOST_PILE, trap.getZone());
    }

    /**
     * Dark's first turn: Stormtrooper 1 and Rebel Trooper 1 at the Marketplace. Dark initiates a battle there; Light
     * plays It's A Trap! (3 Force) on the "battle just initiated" window and cancels it.
     */
    static void lightCancelsDarksBattle(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        var trap = scn.GetLSCard("trap");
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.MoveCardsToLSHand(trap);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSExpectDecision("Battle just initiated");
        scn.LSPlayCard(trap);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(Zone.TOP_OF_LOST_PILE, trap.getZone());
    }

    /**
     * Dark's first turn: Chief Retwin (with {@code stormtroopers} Stormtroopers) against Rebel Trooper 1 at the
     * Marketplace. Dark initiates a battle there and, in the weapons segment, Chief Retwin hides (3 Force).
     */
    static void darkHidesRetwin(VirtualTableScenario scn, int stormtroopers) {
        var site = scn.GetDSStartingLocation();
        var retwin = scn.GetDSCard("retwin");
        scn.MoveCardsToLocation(site, retwin, scn.GetLSFiller(1));
        for (int i = 1; i <= stormtroopers; i++)
            scn.MoveCardsToLocation(site, scn.GetDSFiller(i));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.DSExpectDecision("Choose weapons segment action");
        scn.DSUseCardAction(retwin, "'Hide' from battle");
        scn.PassAllResponses();
        assertEquals(Zone.AT_LOCATION, retwin.getZone());
    }

    /**
     * Light's first turn: an X-wing and a TIE Fighter at Dantooine. Light initiates a battle there, Dark passes on the
     * "battle just initiated" window, and Light plays Hyper Escape: the X-wing moves away and the battle ends.
     */
    static void lightHyperEscapesFromItsOwnBattle(VirtualTableScenario scn) {
        var dantooine = scn.GetDSStartingLocation();
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLocation(dantooine, xwing, scn.GetDSCard("tie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("hyper"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(dantooine, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSExpectDecision("Battle just initiated");
        scn.LSPlayCard(scn.GetLSCard("hyper"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertNotEquals(dantooine, xwing.getAtLocation());
        assertTrue(xwing.getZone().isInPlay());
    }
}
