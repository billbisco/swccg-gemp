package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.isInZone;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.step;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * We're Leaving (V) (Virtual Set 4): 204_15o, the first printing (29 June 2016 to 9 March 2026).
 */
public class Card_204_015_TextStates_Tests {
    @Test
    public void WereLeavingPrintedText() {
        assertTextState("204_15o", "Deploy on table. Once per game, may stack the top card of your Lost Pile beneath Credits Will Do Fine. May examine cards stacked beneath Credits Will Do Fine and place any two in owner's Lost Pile to [upload] (or retrieve into hand) a starship. [Immune to Alter.]",
                "Printed", "2016-06-29", "2026-03-09");
    }

    private static VirtualTableScenario table() {
        var scn = start(Map.of("leaving", "204_15o", "credits", "12_42", "lost1", "1_28", "lost2", "1_27", "falcon", "1_143", "xwing", "1_146"),
                Map.of("st1", "1_194", "st2", "1_194"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("leaving"), scn.GetLSCard("credits"));
        return scn;
    }

    @Test
    public void WereLeavingPrintedStacksTopCardOfLostPileOncePerGame() {
        var scn = table();
        var leaving = scn.GetLSCard("leaving");
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost1"), scn.GetLSCard("lost2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(leaving, "Stack top card");
        stepUntil(scn, () -> scn.AwaitingLSControlPhaseActions() || scn.AwaitingDSControlPhaseActions());
        assertTrue(scn.IsStackedOn(scn.GetLSCard("credits"), scn.GetLSCard("lost2")));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(leaving, "Stack top card"));
    }

    @Test
    public void WereLeavingPrintedTradesTwoStackedCardsForAStarship() {
        //test1: from Reserve Deck; test2: retrieved into hand; both cards go to their owner's Lost Pile
        for (boolean retrieve : new boolean[]{false, true}) {
            var scn = table();
            scn.StackCardsFaceDownOn(scn.GetLSCard("credits"), scn.GetDSCard("st1"), scn.GetDSCard("st2"));
            scn.SkipToLSTurn(Phase.ACTIVATE);
            if (retrieve)
                scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("falcon"));
            scn.SkipToPhase(Phase.CONTROL);
            if (!retrieve)
                scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("falcon"));
            scn.LSUseCardAction(scn.GetLSCard("leaving"), retrieve ? "Retrieve a starship" : "Take a starship");
            for (int i = 0; i < 30 && !isInZone(scn.GetLSCard("falcon"), Zone.HAND); ++i) {
                if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("falcon")))
                    scn.LSChooseCard(scn.GetLSCard("falcon"));
                else
                    step(scn);
            }
            assertInHand(scn.GetLSCard("falcon"));
            assertInZone(Zone.LOST_PILE, scn.GetDSCard("st1"), scn.GetDSCard("st2"));
        }
    }
}
