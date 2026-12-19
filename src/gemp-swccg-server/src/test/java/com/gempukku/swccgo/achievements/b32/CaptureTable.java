package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Captures, deliveries and releases played with real cards at Dark's Tatooine: Marketplace and Jabba's Palace: Dungeon
 * (6_164, a prison).
 * <ul>
 *     <li>Hidden Weapons (6_154): "If Boba Fett ... is present during the weapons phase of a battle, target one
 *     opponent's character present. Draw Destiny: (0-1) no effect (2-3) character immediately captured (4-5) character
 *     is hit (6+) character immediately lost." Boba Fett (5_91) against a Rebel Trooper (1_28).</li>
 *     <li>We Have A Prisoner (2_142): "Use 1 Force if opponent's character is about to be lost or forfeited from battle.
 *     It is captured instead." Darth Vader (1_168, power 6) battles the Rebel Trooper (power 1).</li>
 *     <li>Binders (5_106): "Deploy on one of your warriors or bounty hunters. May now escort any number of captives."</li>
 *     <li>Arc Welder (6_49) on R5-D4 (2_15, an R-unit): "During your control phase, may use 2 Force to release an
 *     escorted captive present."</li>
 *     <li>8D8 (6_1): "Once during each of your turns, if with any imprisoned captive, may draw destiny: if destiny &gt;
 *     3, randomly select one captive there to be released."</li>
 * </ul>
 */
final class CaptureTable {
    private CaptureTable() {
    }

    static VirtualTableScenario table() {
        var scn = B32Table.open(
                Map.of("trooper", "1_28", "trooper2", "1_28", "leia", "1_17", "r5d4", "2_15", "welder", "6_49",
                        "eightD8", "6_1"),
                Map.of("vader", "1_168", "boba", "5_91", "storm", "1_194", "hidden", "6_154", "prisoner", "2_142",
                        "binders", "5_106", "dungeon", "6_164"));
        scn.StartGame();
        return scn;
    }

    static PhysicalCardImpl market(VirtualTableScenario scn) {
        return scn.GetDSStartingLocation();
    }

    /** Boba Fett and the Rebel Trooper at the Marketplace; Dark battles there and plays Hidden Weapons, destiny {@code destiny}. */
    static void bobaPlaysHiddenWeapons(VirtualTableScenario scn, int destiny) {
        var trooper = scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(market(scn), scn.GetDSCard("boba"), trooper);
        scn.MoveCardsToDSHand(scn.GetDSCard("hidden"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(1);
        scn.DSInitiateBattle(market(scn));
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("hidden"));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
    }

    /**
     * Vader battles the Rebel Trooper at the Marketplace; Light forfeits it to the 5 battle damage and Dark answers with
     * We Have A Prisoner, seizing it with Vader. Light pays the other 3 from its Reserve Deck.
     */
    static void vaderCapturesTrooper(VirtualTableScenario scn) {
        var trooper = scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(market(scn), scn.GetDSCard("vader"), trooper);
        scn.MoveCardsToDSHand(scn.GetDSCard("prisoner"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(5);

        scn.DSInitiateBattle(market(scn));
        scn.SkipToDamageSegment(false);
        // Vader 6 against the trooper 1: Light owes 5.
        assertEquals(5, scn.GetUnpaidLSBattleDamage());
        scn.LSChooseCard(trooper);
        scn.DSPlayCard(scn.GetDSCard("prisoner"));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        scn.DSChooseOption("Seize");
        scn.PassAllResponses();

        assertTrue(trooper.isCaptive());
        assertEquals(scn.GetDSCard("vader"), trooper.getAttachedTo());
        // The trooper's forfeit 2 still counts: Light pays the other 3.
        assertEquals(3, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** Same battle, but Dark lets the forfeit happen: the trooper (forfeit 2) goes to the Lost Pile, Light pays 3 more. */
    static void vaderBattlesAndTrooperIsForfeited(VirtualTableScenario scn) {
        var trooper = scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(market(scn), scn.GetDSCard("vader"), trooper);
        scn.MoveCardsToDSHand(scn.GetDSCard("prisoner"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(5);

        scn.DSInitiateBattle(market(scn));
        scn.SkipToDamageSegment(false);
        assertEquals(5, scn.GetUnpaidLSBattleDamage());
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(trooper));
        assertEquals(3, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** The Dungeon is on table and Boba Fett, there, escorts Leia (put in place). */
    static void bobaHoldsLeiaAtTheDungeon(VirtualTableScenario scn) {
        var dungeon = scn.GetDSCard("dungeon");
        scn.MoveLocationToTable(dungeon);
        scn.MoveCardsToLocation(dungeon, scn.GetDSCard("boba"));
        scn.CaptureCardWith(scn.GetDSCard("boba"), scn.GetLSCard("leia"));
        assertTrue(scn.GetLSCard("leia").isCaptive());
    }
}
