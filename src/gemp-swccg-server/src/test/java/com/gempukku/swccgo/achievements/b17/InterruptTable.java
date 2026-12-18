package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertNotEquals;

/**
 * Interrupts played for real in a deploy phase. Each helper plays one Interrupt to the end and then the other player
 * passes, so the next Interrupt can be played.
 * <ul>
 *   <li>Dark: Scanning Crew (1_266: use 1 Force to look at Light's hand; Light holds Figrin D'an and a Vaporator, no
 *   Rebel), Ommni Box (1_262: shuffle a pile), Defensive Fire (4_140: a random card from Light's hand to its Used Pile),
 *   Fear (4_141: Light loses 1 Force from its Reserve Deck) and Imperial Supply (3_128, USED: lose 1 Force to activate
 *   2 Force).</li>
 *   <li>Light: The Bith Shuffle (1_115: shuffle a pile), Blue Milk (2_46, USED: a player activates 1 Force), Tunnel
 *   Vision (4_67: take a card into hand from the Force Pile), All Wings Report In (7_82) on one X-wing and Nar Shaddaa
 *   Wind Chimes (6_72) on one Rebel Trooper (destiny 0 &lt; 1: retrieve 1).</li>
 * </ul>
 * A player's actions are listed when a phase starts, so Interrupts go into hand before the phase they are played in.
 */
final class InterruptTable {
    private InterruptTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    for (int i = 1; i <= 20; i++)
                        put("bith" + i, "1_115");
                    put("milk", "2_46");
                    put("tunnel", "4_67");
                    put("allWings", "7_82");
                    put("chimes", "6_72");
                    put("xwing", "1_146");
                    put("figrin", "1_9");
                    put("vaporator", "1_41");
                }},
                new HashMap<>() {{
                    for (int i = 1; i <= 20; i++)
                        put("ommni" + i, "1_262");
                    put("crew1", "1_266");
                    put("crew2", "1_266");
                    put("defensiveFire", "4_140");
                    put("fear", "4_141");
                    put("supply", "3_128");
                }},
                30, 30,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Dark's first turn: {@code names} go into Dark's hand, Light holds Figrin D'an and a Vaporator; Dark's deploy phase. */
    static void darkDeployPhaseWith(VirtualTableScenario scn, String... names) {
        scn.MoveCardsToLSHand(scn.GetLSCard("figrin"), scn.GetLSCard("vaporator"));
        darkHand(scn, names);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(5);
    }

    /** Dark's next turn: {@code names} go into Dark's hand at the start of the turn; Dark's deploy phase. */
    static void nextDarkDeployPhaseWith(VirtualTableScenario scn, String... names) {
        scn.SkipToDSTurn(Phase.ACTIVATE);
        darkHand(scn, names);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(5);
    }

    /** Light's first turn: {@code names} go into Light's hand at the start of the turn; Light's deploy phase. */
    static void lightDeployPhaseWith(VirtualTableScenario scn, String... names) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(29), scn.GetLSFiller(30));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        for (String name : names)
            scn.MoveCardsToLSHand(scn.GetLSCard(name));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSActivateForceCheat(5);
    }

    private static void darkHand(VirtualTableScenario scn, String... names) {
        for (String name : names)
            scn.MoveCardsToDSHand(scn.GetDSCard(name));
    }

    static void darkScanningCrew(VirtualTableScenario scn, String name) {
        var crew = scn.GetDSCard(name);
        scn.DSPlayCard(crew);
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        darkPlayed(scn, crew);
    }

    static void darkOmmniBox(VirtualTableScenario scn, String name) {
        var box = scn.GetDSCard(name);
        scn.DSPlayCard(box);
        scn.DSExpectDecision("Choose card pile");
        scn.DSDecided(scn.DSGetCardChoices().getFirst());
        scn.PassAllResponses();
        darkPlayed(scn, box);
    }

    static void darkDefensiveFire(VirtualTableScenario scn) {
        var fire = scn.GetDSCard("defensiveFire");
        scn.DSPlayCard(fire, "Place card from opponent's hand");
        scn.PassAllResponses();
        darkPlayed(scn, fire);
    }

    static void darkFear(VirtualTableScenario scn) {
        var fear = scn.GetDSCard("fear");
        scn.DSPlayCard(fear);
        scn.PassAllResponses();
        scn.LSChoose("Lose 1 Force from Reserve Deck");
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        darkPlayed(scn, fear);
    }

    static void darkImperialSupply(VirtualTableScenario scn) {
        var supply = scn.GetDSCard("supply");
        scn.DSPlayCard(supply, "USED");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        darkPlayed(scn, supply);
    }

    static void lightBithShuffle(VirtualTableScenario scn, String name) {
        var bith = scn.GetLSCard(name);
        scn.LSPlayCard(bith);
        scn.LSExpectDecision("Choose card pile");
        scn.LSDecided(scn.LSGetCardChoices().getFirst());
        scn.PassAllResponses();
        lightPlayed(scn, bith);
    }

    static void lightBlueMilk(VirtualTableScenario scn) {
        var milk = scn.GetLSCard("milk");
        scn.LSPlayCard(milk, "USED");
        scn.LSExpectDecision("Choose player");
        scn.LSChoose("Light side");
        scn.PassAllResponses();
        lightPlayed(scn, milk);
    }

    static void lightTunnelVision(VirtualTableScenario scn) {
        var tunnel = scn.GetLSCard("tunnel");
        scn.LSPlayCard(tunnel);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose card to take into hand");
        scn.LSDecided(scn.LSGetCardChoices().getFirst());
        scn.PassAllResponses();
        lightPlayed(scn, tunnel);
    }

    /** All Wings Report In on the one X-wing: destiny 0 &lt; 1, retrieve 1. */
    static void lightAllWings(VirtualTableScenario scn) {
        var allWings = scn.GetLSCard("allWings");
        scn.PrepareLSDestiny(0);
        scn.LSPlayCard(allWings, "Target");
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        lightPlayed(scn, allWings);
    }

    /** Nar Shaddaa Wind Chimes on the one Rebel Trooper: destiny 0 &lt; 1, retrieve 1. */
    static void lightWindChimes(VirtualTableScenario scn) {
        var chimes = scn.GetLSCard("chimes");
        scn.PrepareLSDestiny(0);
        scn.LSPlayCard(chimes, "Target");
        scn.LSChooseCard(scn.GetLSFiller(1));
        scn.PassAllResponses();
        lightPlayed(scn, chimes);
    }

    /** The Interrupt has left Dark's hand and Light, whose turn to act it now is, passes. */
    private static void darkPlayed(VirtualTableScenario scn, PhysicalCardImpl interrupt) {
        assertNotEquals(Zone.HAND, interrupt.getZone());
        scn.LSPass();
    }

    /** The Interrupt has left Light's hand and Dark, whose turn to act it now is, passes. */
    private static void lightPlayed(VirtualTableScenario scn, PhysicalCardImpl interrupt) {
        assertNotEquals(Zone.HAND, interrupt.getZone());
        scn.DSPass();
    }
}
