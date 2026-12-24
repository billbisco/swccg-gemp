package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Shawn Valdez (3_19o; docs/legacy-versions.md "Text states").
 * As printed the move is not the troopers' regular move: troopers that already moved may move, and may still move later.
 */
public class Card_3_019_TextStates_Tests extends TextStateTestBase {
    @Test
    public void ShawnValdezPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_19o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_19", "Printed",
                "When you initiate a battle at same site as Shawn, your troopers at adjacent sites who have not already battled this turn may immediately move to same site (at normal use of the Force).",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(3, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(4, blueprint.getForfeit(), VirtualTableScenario.epsilon);
    }

    /** Shawn's owner battles at his site and moves a Rebel Trooper there from the adjacent Cantina; returns whether it may still move later. */
    private static boolean mayMoveAgain(String id) {
        var scn = ground(Map.of("shawn", id, "trooper", "1_28"), Map.of("cantina", "1_290"));
        var site = scn.GetDSStartingLocation();
        var shawn = scn.GetLSCard("shawn");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        assertTrue(scn.IsAdjacentTo(site, scn.GetDSCard("cantina")));
        scn.MoveCardsToLocation(site, shawn, scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), trooper);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(passResponsesUntil(scn, () -> lightMay(scn, shawn, "Move adjacent trooper here")));
        scn.LSUseCardAction(shawn, "Move adjacent trooper here");
        scn.LSChooseCard(trooper);
        if (scn.LSHasCardChoiceAvailable(site)) {
            scn.LSChooseCard(site);
        }
        scn.PassAllResponses();
        assertAtLocation(site, trooper);
        assertEquals(force - 2, scn.GetLSForcePileCount());
        for (int i = 0; i < 40 && scn.GetCurrentPhase() == Phase.BATTLE; ++i) {
            if (scn.AwaitingLSBattleDamagePayment()) {
                scn.LSPayBattleDamageFromReserveDeck();
            }
            else if (scn.AwaitingDSBattleDamagePayment()) {
                scn.DSPayBattleDamageFromReserveDeck();
            }
            else {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        assertEquals(Phase.MOVE, scn.GetCurrentPhase());
        return lightMay(scn, trooper, "Move");
    }

    @Test
    public void ShawnValdezPrintedMoveIsNotTheTroopersRegularMove() {
        assertTrue(mayMoveAgain("3_19o"));
        assertFalse(mayMoveAgain("3_19"));
    }
}
