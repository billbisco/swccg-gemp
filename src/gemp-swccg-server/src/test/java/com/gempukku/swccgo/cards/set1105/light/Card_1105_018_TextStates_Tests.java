package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.StackOneCardFromHandEffect;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Scrambled Transmission (V), printed text of the slip: no exception for Monnok; peeks at any face-down card just placed on table. */
public class Card_1105_018_TextStates_Tests {
    @Test
    public void ScrambledTransmissionPrintedTextProtectsHandFromMonnokToo() {
        for (String id : new String[]{"1105_18o", "1105_18"}) {
            var scn = scenario("L:scrambled=" + id, "D:monnok=2_135");
            var monnok = scn.GetDSCard("monnok");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("scrambled"));
            var mq = scn.game().getModifiersQuerying();
            assertEquals(id, id.endsWith("o"), mq.mayNotLookAtOpponentsHand(scn.gameState(), monnok, scn.DS));
            assertEquals(id, id.endsWith("o"), mq.mayNotRemoveCardsFromOpponentsHand(scn.gameState(), monnok, scn.DS));
            while (scn.GetLSHandCount() < 13)
                scn.MoveCardsToLSHand(scn.GetTopOfLSReserveDeck());
            assertFalse(mq.mayNotLookAtOpponentsHand(scn.gameState(), monnok, scn.DS));
        }
    }

    @Test
    public void ScrambledTransmissionPrintedTextPeeksAtAFaceDownCardJustPlacedOnTableOncePerTurn() {
        for (String id : new String[]{"1105_18o", "1105_18"}) {
            // Deep Hatred places combat cards face down under a Dark Jedi
            var scn = scenario("L:scrambled=" + id, "L:delay=2_34", "D:hatred=13_65", "D:vader=1_168", "D:c1=1_171", "D:c2=1_177");
            var scrambled = scn.GetLSCard("scrambled");
            var vader = scn.GetDSCard("vader");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(scrambled);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("hatred"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
            scn.MoveCardsToDSHand(scn.GetDSCard("c1"), scn.GetDSCard("c2"));
            scn.SkipToLSTurn(Phase.CONTROL);
            boolean original = id.endsWith("o");
            assertFalse(scn.LSCardActionAvailable(scrambled, "Peek"));
            scn.SkipToDSTurn(Phase.DEPLOY);
            boolean[] offered = new boolean[2];
            for (int i = 0; i < 2; ++i) {
                int n = i;
                var card = scn.GetDSCard("c" + (i + 1));
                if (i == 0)
                    scn.DSUseCardAction(scn.GetDSCard("hatred"));
                else // Deep Hatred itself does so once per phase
                    scn.DSExecuteAdHocEffect(vader, new StackOneCardFromHandEffect(new TopLevelGameTextAction(vader, vader.getCardId()), card, vader, true));
                for (int step = 0; step < 20 && card.getZone() == Zone.HAND; ++step) {
                    if (selectable(scn, scn.DS, card)) scn.DSChooseCard(card);
                    else if (selectable(scn, scn.DS, vader)) scn.DSChooseCard(vader);
                    else scn.PlayerPass(scn.GetDecidingPlayer());
                }
                assertEquals(Zone.STACKED_FACE_DOWN, card.getZone());
                stepUntil(scn, () -> (offered[n] |= offered(scn, scn.LS, scrambled, "Peek at face-down card"))
                        || scn.GetDecidingPlayer().equals(scn.DS) && scn.AwaitingDSDeployPhaseActions());
                if (offered[n]) {
                    scn.LSUseCardAction(scrambled, "Peek at face-down card");
                    stepUntil(scn, () -> scn.GetAwaitingDecision(scn.LS) != null && scn.GetAwaitingDecision(scn.LS).getDecisionParameters().containsKey("cardId"));
                    assertTrue(scn.LSHasCardChoiceAvailable(card));
                }
                again(scn, scn.DS);
            }
            assertEquals(id, original, offered[0]);
            assertFalse("once per turn", offered[1]);
        }
    }
}
