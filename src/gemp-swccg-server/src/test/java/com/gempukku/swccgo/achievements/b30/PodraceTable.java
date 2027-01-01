package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Boonta Eve Podrace (Dark, 11_079) on Tatooine: Podrace Arena (11_094), with Anakin's Podracer (Light, 11_047) or
 * Sebulba's Podracer (Dark, 11_097) at the arena, and Tatooine: Podracer Bay (11_045; both sides: "If you control,
 * once per turn may exchange your top race destiny with top card of Lost Pile."). Dark initiates the race in its control
 * phase; in each of Dark's control phases each player may draw race destiny (Anakin's Podracer draws 2, Sebulba's adds
 * 3 to each of Dark's). A race total over 24 (and over the opponent's) wins in the next move phase. Each side's destiny
 * pack has one card of each destiny 0 to 7; "seven" and "sevenB" are two more destiny 7 cards a side (Bionic Hand 5_12,
 * Closed Door 8_120). Adapted from batch b24's PodraceTable.
 */
final class PodraceTable {
    private PodraceTable() {
    }

    /** {@code lightRaces}: Light races with Anakin's Podracer and a Rebel Trooper holds the bay; else Dark with Sebulba's and a Stormtrooper. */
    static VirtualTableScenario ready(boolean lightRaces) {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("anakins", "11_047", "seven", "5_12", "sevenB", "5_12", "bay", "11_045", "rebel", "1_028")),
                new HashMap<>(Map.of("arena", "11_094", "boonta", "11_079", "sebulbas", "11_097", "seven", "8_120", "sevenB", "8_120", "trooper", "1_194")),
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
        var bay = scn.GetLSCard("bay");
        scn.MoveLocationToTable(arena);
        scn.MoveLocationToTable(bay);
        scn.AttachCardsTo(arena, scn.GetDSCard("boonta"));
        if (lightRaces) {
            scn.MoveCardsToLocation(arena, scn.GetLSCard("anakins"));
            scn.MoveCardsToLocation(bay, scn.GetLSCard("rebel"));
        }
        else {
            scn.MoveCardsToLocation(arena, scn.GetDSCard("sebulbas"));
            scn.MoveCardsToLocation(bay, scn.GetDSCard("trooper"));
        }
        return scn;
    }

    /** Dark's control phase: Dark initiates the Podrace, then Light acts first. */
    static void initiate(VirtualTableScenario scn) {
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("boonta"), "Initiate a Podrace");
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Control action");
    }

    /**
     * Light races to 7 + 7 = 14 in Dark's first control phase and 6 + 5 = 25 in the second. With {@code exchange}, in
     * between, in its own deploy phase, Light exchanges its top race destiny (a 7) with the top of its Lost Pile (another
     * 7) at Podracer Bay: the total stays 14. Dark draws none.
     */
    static void lightRacesTo25(VirtualTableScenario scn, boolean exchange) {
        initiate(scn);
        lightDrawsTwo(scn, scn.GetLSDestiny(7), scn.GetLSCard("seven"));
        darkThenLightPass(scn);
        if (exchange) {
            var sevenB = scn.GetLSCard("sevenB");
            scn.MoveCardsToTopOfLSLostPile(sevenB);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSUseCardAction(scn.GetLSCard("bay"), "Exchange top race destiny with top of Lost Pile");
            scn.PassAllResponses();
            assertEquals(Zone.STACKED, sevenB.getZone());
            assertEquals(14, raceTotal(scn, scn.LS), scn.epsilon);
        }
        nextDarkControlPhase(scn);
        scn.DSPass();
        lightDrawsTwo(scn, scn.GetLSDestiny(6), scn.GetLSDestiny(5));
        darkThenLightPass(scn);
        assertEquals(25, raceTotal(scn, scn.LS), scn.epsilon);
        assertEquals(0, raceTotal(scn, scn.DS), scn.epsilon);
    }

    /**
     * Dark, with Sebulba's Podracer, draws one race destiny in each of three control phases: (7 + 3) + (7 + 3) +
     * (6 + 3) = 29. After the first, in its deploy phase, Dark exchanges its top race destiny (a 7) with the top of its
     * Lost Pile (another 7) at Podracer Bay. Light draws none.
     */
    static void darkExchangesAndRacesTo29(VirtualTableScenario scn) {
        var sevenB = scn.GetDSCard("sevenB");
        scn.MoveCardsToTopOfDSLostPile(sevenB);
        initiate(scn);
        scn.LSPass();
        darkDrawsOne(scn, scn.GetDSDestiny(7));
        lightThenDarkPass(scn);
        scn.DSUseCardAction(scn.GetLSCard("bay"), "Exchange top race destiny with top of Lost Pile");
        scn.PassAllResponses();
        assertEquals(Zone.STACKED, sevenB.getZone());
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

    /** Dark draws one race destiny and stacks it on Sebulba's Podracer. Light acts next. */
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
     * Dark's move phase: Light has the winning total. Dark loses 6 Force, Light retrieves, the four race destiny go to
     * Light's Used Pile (Light picks the order three times) and Anakin's Podracer is lost.
     */
    static void lightWinsInDarksMovePhase(VirtualTableScenario scn) {
        int darkBefore = scn.GetDSReserveDeckCount() + scn.GetDSForcePileCount() + scn.GetDSUsedPileCount();
        scn.SkipToPhase(Phase.MOVE);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        orderUsedPile(scn, scn.LS);
        orderUsedPile(scn, scn.LS);
        orderUsedPile(scn, scn.LS);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Move action");
        assertEquals(6, darkBefore - scn.GetDSReserveDeckCount() - scn.GetDSForcePileCount() - scn.GetDSUsedPileCount());
        assertFalse(scn.gameState().isDuringPodrace());
    }

    /**
     * Dark's move phase: Dark has the winning total. Light loses 6 Force, Dark retrieves, the three race destiny go to
     * Dark's Used Pile (Dark picks the order twice) and the Podracer is lost.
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
