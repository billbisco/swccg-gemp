package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 216_26 against the current card. */
public class Card_216_026_TextStates_Tests {
    @Test
    public void DagobahYodasHutPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "216_26o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "216_26", "Printed", LocalDate.of(2021, 9, 3),
                null);
        assertEquals("If Yoda here or [Set 16] Yoda 'communing,' once per turn, may subtract 2 from attrition against you.", card.getLocationLightSideGameText());
        assertEquals("If Yoda here or [Set 16] Yoda 'communing,' Broken Concentration is canceled.", card.getLocationDarkSideGameText());
        assertEquals(0, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
        assertTrue(card.hasVirtualSuffix());
    }

    private static VirtualTableScenario brokenConcentration(String id, String canceledSide) {
        var scn = started(cards("site", id, "communing", "216_24", "yoda", "216_38", "luke", "1_19"), cards("concentration", "4_118", "vader", "1_168", "trooper", "1_194"));
        scn.MoveLocationToTable(scn.GetLSCard("site"));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("communing"));
        scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("yoda"));
        if (canceledSide != null)
            cancelSide(scn, scn.GetLSCard("site"), canceledSide);
        stepTo(scn, LS, Phase.CONTROL);
        scn.MoveCardsToSideOfTable(scn.GetDSCard("concentration"));
        stepTo(scn, DS, Phase.CONTROL);
        return scn;
    }

    @Test
    public void DagobahYodasHutPrintedCancelsBrokenConcentrationOnTheDarkSide() {
        for (String id : new String[]{"216_26o", "216_26"}) {
            String sideWithText = id.equals("216_26o") ? DS : LS;
            for (String canceled : new String[]{null, DS, LS}) {
                var scn = brokenConcentration(id, canceled);
                assertInZone(sideWithText.equals(canceled) ? Zone.SIDE_OF_TABLE : Zone.LOST_PILE, scn.GetDSCard("concentration"));
            }
        }
    }

    @Test
    public void DagobahYodasHutPrintedSubtractsTwoFromAttritionAgainstYou() {
        var scn = brokenConcentration("216_26o", null);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        battle(scn, DS, scn.GetDSStartingLocation());
        for (int i = 0; i < 40 && !scn.DSDecisionAvailable("battle destiny?"); i++)
            step(scn);
        scn.PrepareDSDestiny(5);
        passUntil(scn, LS, scn.GetLSCard("site"), "Reduce attrition");
        float before = scn.gameState().getBattleState().getAttritionTotal(scn.game(), LS);
        scn.LSUseCardAction(scn.GetLSCard("site"), "Reduce attrition");
        for (int i = 0; i < 40 && !battleDecided(scn); i++)
            step(scn);
        assertEquals(before - 2, scn.gameState().getBattleState().getAttritionTotal(scn.game(), LS), 0.01);
    }
}
