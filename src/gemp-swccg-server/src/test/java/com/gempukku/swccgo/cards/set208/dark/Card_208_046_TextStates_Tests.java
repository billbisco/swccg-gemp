package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.forceUsed;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.isInZone;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.step;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * You Know What I've Come For (Virtual Set 8): 208_46o, the first printing (30 November 2017 to 9 July 2018).
 */
public class Card_208_046_TextStates_Tests {
    @Test
    public void YouKnowWhatIveComeForPrintedText() {
        var card = assertTextState("208_46o", "LOST: Deploy a [First Order] shuttle (deploy -2) from hand (or Reserve Deck; reshuffle). STARTING: Deploy Jakku: Landing Site, Bow To The First Order, and one Effect that deploys on table and is always immune to Alter. Place this Interrupt in hand.",
                "Printed", "2017-11-30", "2018-07-09");
        assertEquals(CardSubtype.LOST_OR_STARTING, card.getCardSubtype());
    }

    @Test
    public void YouKnowWhatIveComeForPrintedDeploysAFirstOrderShuttleForTwoLess() {
        //test1: from hand or from Reserve Deck; test2: deploy -2; test3: Lost Interrupt; test4: a [First Order] shuttle only
        for (boolean fromHand : new boolean[]{true, false}) {
            var scn = start(Map.of(), Map.of("know", "208_46o", "shuttle", "204_55", "lambda", "8_168", "yavin4", "1_296"));
            var shuttle = scn.GetDSCard("shuttle");
            scn.MoveLocationToTable(scn.GetDSCard("yavin4"));
            scn.MoveCardsToDSHand(scn.GetDSCard("know"));
            if (fromHand)
                scn.MoveCardsToDSHand(shuttle, scn.GetDSCard("lambda"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSActivateForceCheat(8);
            assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("know")));
            if (!fromHand)
                scn.MoveCardsToTopOfDSReserveDeck(shuttle, scn.GetDSCard("lambda"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(fromHand, scn.DSCardPlayAvailable(scn.GetDSCard("know"), "from hand"));
            int cost = Math.round(shuttle.getBlueprint().getDeployCost());
            int used = forceUsed(scn, scn.DS, () -> {
                scn.DSPlayCard(scn.GetDSCard("know"), fromHand ? "Deploy shuttle from hand" : "Deploy shuttle from Reserve Deck");
                for (int i = 0; i < 40 && !isInZone(shuttle, Zone.AT_LOCATION); ++i) {
                    if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(shuttle)) {
                        assertEquals(1, scn.DSGetSelectableCount()); //test4
                        scn.DSChooseCard(shuttle);
                    }
                    else if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("yavin4")))
                        scn.DSChooseCard(scn.GetDSCard("yavin4"));
                    else
                        step(scn);
                }
                stepUntil(scn, scn::AwaitingLSDeployPhaseActions);
            });
            assertAtLocation(scn.GetDSCard("yavin4"), shuttle); //test1
            assertEquals(Math.max(0, cost - 2), used); //test2
            assertInZone(Zone.LOST_PILE, scn.GetDSCard("know")); //test3
        }
    }
}
