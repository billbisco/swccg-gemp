package com.gempukku.swccgo.cards.set225.dark;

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

/** With Thunderous Applause (225_36): older texts.  */
public class Card_225_036_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id) {
        var scn = game(cards(), cards("event", id, "senate", "12_167", "senator", "12_116", "low", "1_194", "low2", "1_194", "high", "1_241", "politician", "12_113"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.AttachCardsTo(scn.GetDSCard("senate"), scn.GetDSCard("event"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("senator"));
        return scn;
    }

    @Test
    public void WithThunderousApplausePrintedText() {
        var event = start("225_36o").GetDSCard("event");
        assertTextState(event, "225_36", "Printed", LocalDate.of(2025, 8, 7));
        assertGameText("Deploy on Galactic Senate. [Set 17] Passel Argente's game text and your Political Effects are canceled. Twice per turn, may target your agenda here: Blockade: Cancel a 'react.' Taxation: Place a card with no printed destiny number > 4 from hand in Used Pile to activate 1 Force. Trade: During your draw phase, place a card from hand in Lost Pile, shuffle that pile, and take top card into hand. Wealth: Subtract 1 from attrition against you.", event);
    }

    /** Taxation with this card; false if it is not offered. */
    private boolean taxes(VirtualTableScenario scn, String card) {
        var event = scn.GetDSCard("event");
        if (!scn.DSCardActionAvailable(event, "Taxation: Activate 1 Force")) return false;
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(event, "Taxation: Activate 1 Force");
        for (int i = 0; i < 20 && scn.GetDSCard(card).getZone() == Zone.HAND; i++) {
            if (mayChoose(scn, DS, scn.GetDSCard("senator"))) scn.DSChooseCard(scn.GetDSCard("senator"));
            else if (mayChoose(scn, DS, scn.GetDSCard(card))) {
                assertFalse(mayChoose(scn, DS, scn.GetDSCard("high")));
                scn.DSChooseCard(scn.GetDSCard(card));
            }
            else step(scn);
        }
        scn.PassAllResponses();
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard(card)));
        assertEquals(force + 1, scn.GetDSForcePileCount());
        scn.LSPass();
        return true;
    }

    @Test
    public void WithThunderousApplausePrintedTaxationUsesAnyCardWithNoDestinyMoreThanFourTwicePerTurn() {
        var scn = start("225_36o");
        assertTrue(scn.GetDSCard("low").getBlueprint().getDestiny() <= 4);
        assertTrue(scn.GetDSCard("high").getBlueprint().getDestiny() > 4);
        assertTrue(scn.GetDSCard("politician").getBlueprint().getDestiny() <= 4);
        scn.MoveCardsToDSHand(scn.GetDSCard("high"), scn.GetDSCard("low"), scn.GetDSCard("politician"), scn.GetDSCard("low2"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(taxes(scn, "low"));
        assertTrue(taxes(scn, "politician"));
        assertFalse(taxes(scn, "low2"));
    }

    @Test
    public void WithThunderousApplausePrintedTaxationMayNotUseACardWithDestinyMoreThanFour() {
        var scn = start("225_36o");
        scn.MoveCardsToDSHand(scn.GetDSCard("high"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("event"), "Taxation"));
    }

    @Test
    public void WithThunderousApplauseCurrentTaxationNeedsACharacterWithPoliticsInstead() {
        var scn = start("225_36");
        scn.MoveCardsToDSHand(scn.GetDSCard("low"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("event"), "Taxation"));
    }
}
