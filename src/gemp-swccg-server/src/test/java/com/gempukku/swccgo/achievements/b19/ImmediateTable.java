package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Immediate Effects deployed for real: Tentacle (2_127, Dark) and Grappling Hook (2_33, Light), "If opponent just
 * played an Interrupt, use 1 Force to deploy on table and stack that Interrupt here." Each helper has one player play
 * an Interrupt and the other deploy an Immediate Effect on it, then the Interrupt resolves and the player whose turn
 * it is to act passes.
 * <ul>
 *   <li>Dark plays Ommni Box (1_262), Imperial Supply (3_128, USED) and Fear (4_141) in its deploy phase;
 *   Light answers with Grappling Hooks.</li>
 *   <li>Light plays The Bith Shuffle (1_115), Tunnel Vision (4_67) and Blue Milk (2_46, USED) in its deploy phase;
 *   Dark answers with Tentacles.</li>
 * </ul>
 */
final class ImmediateTable {
    private ImmediateTable() {
    }

    static VirtualTableScenario table() {
        return B19Table.open(
                new HashMap<>() {{
                    for (int i = 1; i <= 3; i++)
                        put("hook" + i, "2_33");
                    put("bith", "1_115");
                    put("tunnel", "4_67");
                    put("milk", "2_46");
                }},
                new HashMap<>() {{
                    for (int i = 1; i <= 3; i++)
                        put("tentacle" + i, "2_127");
                    put("ommni", "1_262");
                    put("supply", "3_128");
                    put("fear", "4_141");
                }});
    }

    /** Dark's first deploy phase: Dark holds its three Interrupts, Light its three Grappling Hooks; both have Force. */
    static void darkDeployPhase(VirtualTableScenario scn) {
        scn.MoveCardsToDSHand(scn.GetDSCard("ommni"), scn.GetDSCard("supply"), scn.GetDSCard("fear"));
        scn.MoveCardsToLSHand(scn.GetLSCard("hook1"), scn.GetLSCard("hook2"), scn.GetLSCard("hook3"));
        scn.LSActivateForceCheat(5);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    /** Light's first deploy phase: Light holds its three Interrupts, Dark its three Tentacles; both have Force. */
    static void lightDeployPhase(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLSHand(scn.GetLSCard("bith"), scn.GetLSCard("tunnel"), scn.GetLSCard("milk"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tentacle1"), scn.GetDSCard("tentacle2"), scn.GetDSCard("tentacle3"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSActivateForceCheat(5);
        scn.DSActivateForceCheat(5);
    }

    /** Dark plays Ommni Box and Light stacks it on Grappling Hook {@code hook}; the shuffle still happens. */
    static void darkOmmniBoxHooked(VirtualTableScenario scn, String hook) {
        var box = scn.GetDSCard("ommni");
        scn.DSPlayCard(box);
        scn.DSExpectDecision("Choose card pile");
        scn.DSDecided(scn.DSGetCardChoices().getFirst());
        hooked(scn, box, hook);
        scn.LSPass();
    }

    /** Dark plays Imperial Supply (USED: lose 1 Force to activate 2) and Light stacks it on Grappling Hook {@code hook}. */
    static void darkImperialSupplyHooked(VirtualTableScenario scn, String hook) {
        var supply = scn.GetDSCard("supply");
        scn.DSPlayCard(supply, "USED");
        // The cost first: both players pass the Force loss responses, then Dark loses 1 Force.
        scn.LSPass();
        scn.DSPass();
        scn.LSPass();
        scn.DSPass();
        scn.DSPayForceLossFromReserveDeck();
        hooked(scn, supply, hook);
        scn.LSPass();
    }

    /** Dark plays Fear and Light stacks it on Grappling Hook {@code hook}; Light still loses 1 Force to it. */
    static void darkFearHooked(VirtualTableScenario scn, String hook) {
        var fear = scn.GetDSCard("fear");
        scn.DSPlayCard(fear);
        hooked(scn, fear, hook);
        scn.LSChoose("Lose 1 Force from Reserve Deck");
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPass();
    }

    private static void hooked(VirtualTableScenario scn, PhysicalCardImpl interrupt, String hook) {
        var grappling = scn.GetLSCard(hook);
        scn.LSExpectDecision("Playing");
        scn.LSPlayCard(grappling);
        scn.PassAllResponses();
        assertTrue(grappling.getZone().isInPlay());
        assertEquals(Zone.STACKED, interrupt.getZone());
    }

    /** Light plays The Bith Shuffle and Dark stacks it on Tentacle {@code tentacle}; the shuffle still happens. */
    static void lightBithShuffleTentacled(VirtualTableScenario scn, String tentacle) {
        var bith = scn.GetLSCard("bith");
        scn.LSPlayCard(bith);
        scn.LSExpectDecision("Choose card pile");
        scn.LSDecided(scn.LSGetCardChoices().getFirst());
        tentacled(scn, bith, tentacle);
        scn.DSPass();
    }

    /** Light plays Tunnel Vision and Dark stacks it on Tentacle {@code tentacle}; Light still takes a card. */
    static void lightTunnelVisionTentacled(VirtualTableScenario scn, String tentacle) {
        var tunnel = scn.GetLSCard("tunnel");
        scn.LSPlayCard(tunnel);
        tentacled(scn, tunnel, tentacle);
        scn.LSExpectDecision("Choose card to take into hand");
        scn.LSDecided(scn.LSGetCardChoices().getFirst());
        scn.PassAllResponses();
        scn.DSPass();
    }

    /** Light plays Blue Milk (USED) and Dark stacks it on Tentacle {@code tentacle}. */
    static void lightBlueMilkTentacled(VirtualTableScenario scn, String tentacle) {
        var milk = scn.GetLSCard("milk");
        scn.LSPlayCard(milk, "USED");
        scn.LSExpectDecision("Choose player");
        scn.LSChoose("Light side");
        tentacled(scn, milk, tentacle);
        scn.DSPass();
    }

    private static void tentacled(VirtualTableScenario scn, PhysicalCardImpl interrupt, String tentacle) {
        var card = scn.GetDSCard(tentacle);
        scn.DSExpectDecision("Playing");
        scn.DSPlayCard(card);
        scn.PassAllResponses();
        assertTrue(card.getZone().isInPlay());
        assertEquals(Zone.STACKED, interrupt.getZone());
    }
}
