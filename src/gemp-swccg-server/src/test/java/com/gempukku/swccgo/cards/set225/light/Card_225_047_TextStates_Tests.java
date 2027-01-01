package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** How Liberty Dies (225_47): older texts.  */
public class Card_225_047_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id) {
        var scn = game(cards("event", id, "senate", "12_75", "senator", "12_34", "low", "1_28", "low2", "1_28", "high", "1_110", "politician", "12_27"), cards());
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.AttachCardsTo(scn.GetLSCard("senate"), scn.GetLSCard("event"));
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("senator"));
        return scn;
    }

    @Test
    public void HowLibertyDiesPrintedText() {
        var event = start("225_47o").GetLSCard("event");
        assertTextState(event, "225_47", "Printed", LocalDate.of(2025, 8, 7));
        assertGameText("Deploy on Galactic Senate. Your Political Effects are canceled. Twice per turn, may target your agenda here: Justice: During battle, subtract 1 from a just drawn weapon destiny. Order: During any move phase, peek at the top 2 cards of any Reserve Deck and replace in any order. Peace: Subtract 1 from attrition against you. Taxation: Place a card with no printed destiny number > 4 from hand in Used Pile to activate 1 Force.", event);
    }

    /** Taxation with this card; false if it is not offered. */
    private boolean taxes(VirtualTableScenario scn, String card) {
        var event = scn.GetLSCard("event");
        if (!scn.LSCardActionAvailable(event, "Taxation: Activate 1 Force")) return false;
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(event, "Taxation: Activate 1 Force");
        for (int i = 0; i < 20 && scn.GetLSCard(card).getZone() == Zone.HAND; i++) {
            if (mayChoose(scn, LS, scn.GetLSCard("senator"))) scn.LSChooseCard(scn.GetLSCard("senator"));
            else if (mayChoose(scn, LS, scn.GetLSCard(card))) {
                assertFalse(mayChoose(scn, LS, scn.GetLSCard("high")));
                scn.LSChooseCard(scn.GetLSCard(card));
            }
            else step(scn);
        }
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard(card)));
        assertEquals(force + 1, scn.GetLSForcePileCount());
        scn.DSPass();
        return true;
    }

    @Test
    public void HowLibertyDiesPrintedTaxationUsesAnyCardWithNoDestinyMoreThanFourTwicePerTurn() {
        var scn = start("225_47o");
        assertTrue(scn.GetLSCard("low").getBlueprint().getDestiny() <= 4);
        assertTrue(scn.GetLSCard("high").getBlueprint().getDestiny() > 4);
        assertTrue(scn.GetLSCard("politician").getBlueprint().getDestiny() <= 4);
        scn.MoveCardsToLSHand(scn.GetLSCard("high"), scn.GetLSCard("low"), scn.GetLSCard("politician"), scn.GetLSCard("low2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(taxes(scn, "low"));
        assertTrue(taxes(scn, "politician"));
        assertFalse(taxes(scn, "low2"));
    }

    @Test
    public void HowLibertyDiesPrintedTaxationMayNotUseACardWithDestinyMoreThanFour() {
        var scn = start("225_47o");
        scn.MoveCardsToLSHand(scn.GetLSCard("high"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("event"), "Taxation"));
    }

    @Test
    public void HowLibertyDiesCurrentTaxationNeedsACharacterWithPoliticsInstead() {
        var scn = start("225_47");
        scn.MoveCardsToLSHand(scn.GetLSCard("low"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("event"), "Taxation"));
    }
}
