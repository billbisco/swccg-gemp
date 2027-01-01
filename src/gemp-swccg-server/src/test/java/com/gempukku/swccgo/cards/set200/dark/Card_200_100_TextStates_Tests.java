package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** You Cannot Hide Forever (V) (200_100): older texts.  */
public class Card_200_100_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id) {
        var scn = game(cards("anger", "4_16", "didit", "11_25", "trooper", "1_28", "dunes", "1_130", "luke", "1_19"), cards("hide", id, "vader", "1_168", "st", "1_194", "cantina", "1_290"));
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("hide"));
        return scn;
    }

    @Test
    public void YouCannotHideForeverPrintedText() {
        var hide = start("200_100o").GetDSCard("hide");
        assertTextState(hide, "200_100", "Printed", LocalDate.of(2016, 8, 2));
        assertGameText("Plays on table. If an 'insert' card was just inserted or revealed, it is canceled. You lose no Force to Boonta Eve Podrace. While you occupy more battlegrounds than opponent, I Did It! is suspended.", hide);
    }

    @Test
    public void YouCannotHideForeverPrintedCancelsAnInsertCardAsItIsInserted() {
        for (String id : List.of("200_100o", "200_100")) {
            var scn = start(id);
            scn.MoveCardsToLSHand(scn.GetLSCard("anger"));
            ready(scn, LS, Phase.DEPLOY, 5);
            scn.LSPlayCard(scn.GetLSCard("anger"));
            scn.PassAllResponses();
            assertEquals(id, id.equals("200_100o"), scn.GetLSLostPile().contains(scn.GetLSCard("anger")));
        }
    }

    private boolean suspended(String id, boolean moreBattlegrounds) {
        var scn = start(id);
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("didit"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("st"));
        if (!moreBattlegrounds) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.GetLSCard("didit").isSuspended();
    }

    @Test
    public void YouCannotHideForeverPrintedSuspendsIDidItWhileYouOccupyMoreBattlegrounds() {
        assertTrue(suspended("200_100o", true));
        assertFalse(suspended("200_100o", false));
        assertFalse(suspended("200_100", true));
    }

    @Test
    public void YouCannotHideForeverPrintedStopsForceLossToBoontaEvePodrace() {
        for (String id : List.of("200_100o", "200_100")) {
            var scn = game(cards("race", "11_24"), cards("hide", id));
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("hide"));
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("race"));
            ready(scn, LS, Phase.CONTROL, 1);
            var race = scn.GetLSCard("race");
            int lost = scn.GetDSLostPileCount();
            scn.ExecuteAdHocEffect(LS, race, new LoseForceEffect(new TopLevelGameTextAction(race, LS, race.getCardId()), DS, 2));
            for (int i = 0; i < 10 && !scn.AwaitingDSControlPhaseActions() && !scn.AwaitingLSControlPhaseActions(); i++) step(scn);
            assertEquals(lost + (id.equals("200_100o") ? 0 : 2), scn.GetDSLostPileCount());
        }
    }
}
