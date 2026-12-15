package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Boonta Eve Podrace (Dark, 11_079) on Tatooine: Podrace Arena, with Anakin's Podracer (Light) and Sebulba's
 * Podracer (Dark) at the arena. Dark initiates the race in its control phase. In each of Dark's control phases
 * each player may draw race destiny: Anakin's Podracer draws 2 instead of 1, and Sebulba's Podracer adds 3 to each
 * of Dark's race destinies. A race total over 24 (and over the opponent's) wins in the next move phase.
 * Each side's destiny pack has one card of each destiny 0 to 7; "seven" is a second destiny 7 for each side
 * (Bionic Hand, Closed Door).
 */
final class PodraceHarness {
    private PodraceHarness() {
    }

    /** {@code withSebulba} only picks whether Dark has a Podracer at the arena. */
    static VirtualTableScenario ready(boolean withSebulba) {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("anakins", "11_047", "seven", "5_12")),
                new HashMap<>(Map.of("arena", "11_094", "boonta", "11_079", "sebulbas", "11_097", "seven", "8_120")),
                40,
                40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        var arena = scn.GetDSCard("arena");
        scn.MoveLocationToTable(arena);
        scn.AttachCardsTo(arena, scn.GetDSCard("boonta"));
        scn.MoveCardsToLocation(arena, scn.GetLSCard("anakins"));
        if (withSebulba)
            scn.MoveCardsToLocation(arena, scn.GetDSCard("sebulbas"));
        return scn;
    }

    /** Dark's control phase: Dark initiates the Podrace, then Light acts first. */
    static void initiate(VirtualTableScenario scn) {
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("boonta"), "Initiate a Podrace");
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Control action");
    }

    /** Light races to 7 + 7 = 14 in Dark's first control phase, then 6 + 5 = 25 in the second. Dark draws none. */
    static void lightRacesTo25(VirtualTableScenario scn) {
        lightRacesInTwoPhases(scn, 5);
        assertEquals(25, raceTotal(scn, scn.LS), scn.epsilon);
    }

    /** As {@link #lightRacesTo25} with a 4 in place of the 5: 24, which is not more than 24. */
    static void lightRacesTo24(VirtualTableScenario scn) {
        lightRacesInTwoPhases(scn, 4);
        assertEquals(24, raceTotal(scn, scn.LS), scn.epsilon);
    }

    private static void lightRacesInTwoPhases(VirtualTableScenario scn, int last) {
        initiate(scn);
        lightDrawsTwo(scn, scn.GetLSDestiny(7), scn.GetLSCard("seven"));
        darkThenLightPass(scn);
        nextDarkControlPhase(scn);
        scn.DSPass();
        lightDrawsTwo(scn, scn.GetLSDestiny(6), scn.GetLSDestiny(last));
        darkThenLightPass(scn);
        assertEquals(0, raceTotal(scn, scn.DS), scn.epsilon);
    }

    /**
     * Dark, with Sebulba's Podracer, draws one race destiny in each of three control phases: (7 + 3) + (7 + 3) +
     * (6 + 3) = 29. Light draws none.
     */
    static void darkRacesTo29(VirtualTableScenario scn) {
        initiate(scn);
        scn.LSPass();
        darkDrawsOne(scn, scn.GetDSDestiny(7));
        lightThenDarkPass(scn);
        nextDarkControlPhase(scn);
        darkDrawsOne(scn, scn.GetDSCard("seven"));
        lightThenDarkPass(scn);
        nextDarkControlPhase(scn);
        darkDrawsOne(scn, scn.GetDSDestiny(6));
        lightThenDarkPass(scn);
        assertEquals(29, raceTotal(scn, scn.DS), scn.epsilon);
        assertEquals(0, raceTotal(scn, scn.LS), scn.epsilon);
    }

    /** Both players pass, Light first, and the control phase ends. */
    static void lightThenDarkPass(VirtualTableScenario scn) {
        scn.LSPass();
        scn.DSPass();
        scn.DSExpectDecision("Choose Deploy action");
    }

    /** A later control phase of Dark's during the race. Dark acts first. */
    static void nextDarkControlPhase(VirtualTableScenario scn) {
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSExpectDecision("Choose Control action");
    }

    /** Both players pass, in that order, and the control phase ends. */
    static void darkThenLightPass(VirtualTableScenario scn) {
        scn.DSPass();
        scn.LSPass();
        scn.DSExpectDecision("Choose Deploy action");
    }

    /** Light draws two race destiny with Anakin's Podracer and stacks both on it. Dark acts next. */
    static void lightDrawsTwo(VirtualTableScenario scn, PhysicalCardImpl first, PhysicalCardImpl second) {
        scn.MoveCardsToTopOfLSReserveDeck(second, first);
        scn.LSUseCardAction(scn.GetDSCard("boonta"), "Draw race destiny");
        stackLight(scn);
        stackLight(scn);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Control action");
    }

    /** Dark draws one race destiny and stacks it on Sebulba's Podracer (or the arena without one). Light acts next. */
    static void darkDrawsOne(VirtualTableScenario scn, PhysicalCardImpl destiny) {
        scn.MoveCardsToTopOfDSReserveDeck(destiny);
        scn.DSUseCardAction(scn.GetDSCard("boonta"), "Draw race destiny");
        scn.PassAllResponses();
        scn.DSExpectDecision("as a race destiny");
        scn.DSChooseYes();
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Control action");
    }

    /**
     * Dark's move phase: the winner is found. Dark loses 6 Force, Light retrieves (its Lost Pile is empty), the four
     * race destiny go to Light's Used Pile (Light picks the order three times) and Anakin's Podracer is lost.
     */
    static void lightWinsInDarksMovePhase(VirtualTableScenario scn) {
        int darkBefore = scn.GetDSReserveDeckCount() + scn.GetDSForcePileCount() + scn.GetDSUsedPileCount();
        scn.SkipToPhase(Phase.MOVE);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        orderUsedPile(scn);
        orderUsedPile(scn);
        orderUsedPile(scn);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Move action");
        assertEquals(6, darkBefore - scn.GetDSReserveDeckCount() - scn.GetDSForcePileCount() - scn.GetDSUsedPileCount());
        assertFalse(scn.gameState().isDuringPodrace());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("anakins").getZone());
    }

    /**
     * Dark's move phase: Dark has the winning total. Light loses 6 Force, Dark retrieves (its Lost Pile is empty), the
     * three race destiny go to Dark's Used Pile (Dark picks the order twice) and the Podracers are lost.
     */
    static void darkWinsInDarksMovePhase(VirtualTableScenario scn) {
        int lightBefore = scn.GetLSReserveDeckCount() + scn.GetLSForcePileCount() + scn.GetLSUsedPileCount();
        scn.SkipToPhase(Phase.MOVE);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        orderUsedPile(scn, scn.DS);
        orderUsedPile(scn, scn.DS);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Move action");
        assertEquals(6, lightBefore - scn.GetLSReserveDeckCount() - scn.GetLSForcePileCount() - scn.GetLSUsedPileCount());
        assertFalse(scn.gameState().isDuringPodrace());
    }

    /** Dark's move phase with no total over 24: nobody wins and the race goes on. */
    static void nobodyWinsInDarksMovePhase(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.MOVE);
        scn.DSExpectDecision("Choose Move action");
        assertTrue(scn.gameState().isDuringPodrace());
    }

    /**
     * Light draws three race destiny (Anakin's Podracer, after trailing in its draw phase): 5, 6 and 7. It keeps the
     * 7 and the 6 and stacks both. Dark acts next.
     */
    static void lightDrawsThreeAndKeepsTwo(VirtualTableScenario scn) {
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(5), scn.GetLSDestiny(6), scn.GetLSDestiny(7));
        scn.LSUseCardAction(scn.GetDSCard("boonta"), "Draw race destiny");
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose 2 destiny");
        scn.LSChooseCards(scn.GetLSDestiny(7), scn.GetLSDestiny(6));
        stackLight(scn);
        stackLight(scn);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Control action");
    }

    private static void orderUsedPile(VirtualTableScenario scn) {
        orderUsedPile(scn, scn.LS);
    }

    private static void orderUsedPile(VirtualTableScenario scn, String player) {
        scn.PassAllResponses();
        scn.ExpectDecision(player, "Used Pile");
        scn.PlayerDecided(player, scn.GetADParam(player, "cardId")[0]);
    }

    static float raceTotal(VirtualTableScenario scn, String player) {
        return scn.game().getModifiersQuerying().getHighestRaceTotal(scn.gameState(), player);
    }

    private static void stackLight(VirtualTableScenario scn) {
        scn.PassAllResponses();
        scn.LSExpectDecision("as a race destiny");
        scn.LSChooseYes();
    }
}
