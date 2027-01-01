package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * A Bet Against Watto (a-bet-against-watto), People, 3 points, Light Side.
 * Catalog wording: "Your Graxol Kelvyyn retrieves Force because Anakin's Podracer is leading the Podrace."
 * <p>
 * Graxol Kelvyyn (12_6): "While at Podrace Arena, at end of opponent's turn: you retrieve 1 Force if Anakin's Podracer
 * is leading the Podrace, or you lose 1 Force if Anakin's Podracer is losing the Podrace." Dark's Boonta Eve Podrace
 * (11_79) is on its Tatooine: Podrace Arena (11_94) with Anakin's Podracer (11_47, Light: draws 2 race destiny) and
 * Sebulba's Podracer (11_97, Dark: +3 to each of Dark's race destinies). Graxol waits at the arena. Dark initiates the
 * race in its control phase; one player draws race destiny; Graxol's text resolves at the end of Dark's turn.
 */
public class Achievement_a_bet_against_watto_Tests {
    private static final String ID = "a-bet-against-watto";

    private static VirtualTableScenario table() {
        return B26Table.open(
                Map.of("graxol", "12_6", "anakins", "11_47"),
                Map.of("arena", "11_94", "boonta", "11_79", "sebulbas", "11_97"));
    }

    @Test
    public void ABetAgainstWattoCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("A Bet Against Watto", row.name());
        assertEquals("Your Graxol Kelvyyn retrieves Force because Anakin's Podracer is leading the Podrace.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    /** The arena with the Podrace, both Podracers and Graxol; one card in Light's Lost Pile; Dark initiates the race. */
    private static void initiateRace(VirtualTableScenario scn) {
        var arena = scn.GetDSCard("arena");
        scn.MoveLocationToTable(arena);
        scn.AttachCardsTo(arena, scn.GetDSCard("boonta"));
        scn.MoveCardsToLocation(arena, scn.GetLSCard("anakins"), scn.GetDSCard("sebulbas"), scn.GetLSCard("graxol"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("boonta"), "Initiate a Podrace");
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Control action");
    }

    /** Dark's turn runs to its draw phase; both pass it and the turn ends (Graxol's text resolves). */
    private static void endDarksTurn(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.DRAW);
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
    }

    @Test
    public void AnakinsPodracerLeadingAtTheEndOfDarksTurnEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        initiateRace(scn);

        // Light draws two race destiny (5 and 4) with Anakin's Podracer and stacks both: 9 against Dark's 0.
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(4), scn.GetLSDestiny(5));
        scn.LSUseCardAction(scn.GetDSCard("boonta"), "Draw race destiny");
        scn.PassAllResponses();
        scn.LSExpectDecision("as a race destiny");
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.LSExpectDecision("as a race destiny");
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(9, scn.game().getModifiersQuerying().getHighestRaceTotal(scn.gameState(), scn.LS), scn.epsilon);
        awards.AssertNobodyEarned(ID);

        // At the end of Dark's turn Graxol retrieves the one card in Light's Lost Pile.
        endDarksTurn(scn);
        assertEquals(0, scn.GetLSLostPileCount());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void AnakinsPodracerBehindAtTheEndOfDarksTurnEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        initiateRace(scn);

        // Light passes; Dark draws one race destiny (4 + 3 with Sebulba's Podracer = 7) and stacks it.
        scn.LSPass();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(4));
        scn.DSUseCardAction(scn.GetDSCard("boonta"), "Draw race destiny");
        scn.PassAllResponses();
        scn.DSExpectDecision("as a race destiny");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(7, scn.game().getModifiersQuerying().getHighestRaceTotal(scn.gameState(), scn.DS), scn.epsilon);

        // At the end of Dark's turn Graxol makes Light lose 1 Force instead (the Lost Pile goes from 1 card to 2).
        endDarksTurn(scn);
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSLostPileCount());

        awards.AssertNobodyEarned(ID);
    }
}
