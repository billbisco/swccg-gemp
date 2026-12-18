package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * Cards of seven card types played or deployed for real in one deploy phase (What A Piece Of Junk!). Each helper plays
 * one card to the end; then the other player passes, so the next card can be played.
 * <ul>
 *   <li>Dark: Tatooine (1_289, location), TIE Advanced x1 (1_303, starship) to Tatooine, a Stormtrooper (1_194,
 *   character) and a second one to the Marketplace, Imperial Blaster (1_317, weapon) and Comlink (1_201, device) on the
 *   first Stormtrooper, Blaster Rack (1_211, Effect) and Ommni Box (1_262, Interrupt).</li>
 *   <li>Light: Tatooine (1_127, location), X-wing (1_146, starship) to Tatooine, a Rebel Trooper (1_28, character) to
 *   Cloud City: Chasm Walkway, Blaster (1_152, weapon) and Electrobinoculars (1_35, device) on it, K'lor'slug (1_53,
 *   Effect) and The Bith Shuffle (1_115, Interrupt).</li>
 * </ul>
 */
final class CardTypesTable {
    private CardTypesTable() {
    }

    static VirtualTableScenario table() {
        return B19Table.open(
                new HashMap<>() {{
                    put("tatooine", "1_127");
                    put("xwing", "1_146");
                    put("rebel", "1_28");
                    put("blaster", "1_152");
                    put("bino", "1_35");
                    put("klorslug", "1_53");
                    put("bith", "1_115");
                }},
                new HashMap<>() {{
                    put("tatooine", "1_289");
                    put("tie", "1_303");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("blaster", "1_317");
                    put("comlink", "1_201");
                    put("rack", "1_211");
                    put("ommni", "1_262");
                }});
    }

    /** Dark's first deploy phase with {@code names} in hand and 12 Force. */
    static void darkDeployPhaseWith(VirtualTableScenario scn, String... names) {
        for (String name : names)
            scn.MoveCardsToDSHand(scn.GetDSCard(name));
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    /** Light's first deploy phase with {@code names} in hand and 12 Force. */
    static void lightDeployPhaseWith(VirtualTableScenario scn, String... names) {
        scn.SkipToLSTurn(Phase.ACTIVATE);
        for (String name : names)
            scn.MoveCardsToLSHand(scn.GetLSCard(name));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSActivateForceCheat(12);
    }

    static void darkLocation(VirtualTableScenario scn) {
        var tatooine = scn.GetDSCard("tatooine");
        scn.DSDeployLocation(tatooine);
        scn.PassAllResponses();
        darkDone(scn, tatooine);
    }

    static void darkStarship(VirtualTableScenario scn) {
        var tie = scn.GetDSCard("tie");
        scn.DSDeployCardAndPassResponses(tie, scn.GetDSCard("tatooine"));
        darkDone(scn, tie);
    }

    static void darkCharacter(VirtualTableScenario scn, String name) {
        var trooper = scn.GetDSCard(name);
        scn.DSDeployCardAndPassResponses(trooper, scn.GetDSStartingLocation());
        darkDone(scn, trooper);
    }

    static void darkOnTrooper(VirtualTableScenario scn, String name) {
        var card = scn.GetDSCard(name);
        scn.DSDeployCard(card);
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        darkDone(scn, card);
    }

    static void darkEffect(VirtualTableScenario scn) {
        var rack = scn.GetDSCard("rack");
        scn.DSDeployCard(rack);
        scn.PassAllResponses();
        darkDone(scn, rack);
    }

    static void darkInterrupt(VirtualTableScenario scn) {
        var ommni = scn.GetDSCard("ommni");
        scn.DSPlayCard(ommni);
        scn.DSExpectDecision("Choose card pile");
        scn.DSDecided(scn.DSGetCardChoices().getFirst());
        scn.PassAllResponses();
        assertNotEquals(Zone.HAND, ommni.getZone());
        scn.LSPass();
    }

    static void lightLocation(VirtualTableScenario scn) {
        var tatooine = scn.GetLSCard("tatooine");
        scn.LSDeployLocation(tatooine);
        scn.PassAllResponses();
        lightDone(scn, tatooine);
    }

    static void lightStarship(VirtualTableScenario scn) {
        var xwing = scn.GetLSCard("xwing");
        scn.LSDeployCardAndPassResponses(xwing, scn.GetLSCard("tatooine"));
        lightDone(scn, xwing);
    }

    static void lightCharacter(VirtualTableScenario scn) {
        var rebel = scn.GetLSCard("rebel");
        scn.LSDeployCardAndPassResponses(rebel, scn.GetLSStartingLocation());
        lightDone(scn, rebel);
    }

    static void lightOnRebel(VirtualTableScenario scn, String name) {
        var card = scn.GetLSCard(name);
        scn.LSDeployCard(card);
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        lightDone(scn, card);
    }

    static void lightEffect(VirtualTableScenario scn) {
        var klorslug = scn.GetLSCard("klorslug");
        scn.LSDeployCard(klorslug);
        scn.PassAllResponses();
        lightDone(scn, klorslug);
    }

    static void lightInterrupt(VirtualTableScenario scn) {
        var bith = scn.GetLSCard("bith");
        scn.LSPlayCard(bith);
        scn.LSExpectDecision("Choose card pile");
        scn.LSDecided(scn.LSGetCardChoices().getFirst());
        scn.PassAllResponses();
        assertNotEquals(Zone.HAND, bith.getZone());
        scn.DSPass();
    }

    /** The card is on table and Light, whose turn to act it now is, passes. */
    private static void darkDone(VirtualTableScenario scn, PhysicalCardImpl card) {
        assertTrue(card.getZone().isInPlay());
        scn.LSPass();
    }

    /** The card is on table and Dark, whose turn to act it now is, passes. */
    private static void lightDone(VirtualTableScenario scn, PhysicalCardImpl card) {
        assertTrue(card.getZone().isInPlay());
        scn.DSPass();
    }
}
