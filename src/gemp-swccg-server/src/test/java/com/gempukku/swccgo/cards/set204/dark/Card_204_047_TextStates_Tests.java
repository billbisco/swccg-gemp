package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.offeredBefore;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;

/**
 * Bow To The First Order (Virtual Set 4): 204_47o, the first printing (29 June 2016 to 18 December 2021).
 */
public class Card_204_047_TextStates_Tests {
    @Test
    public void BowToTheFirstOrderPrintedText() {
        assertTextState("204_47o", "Deploy on table. Once per game, may [upload] Finalizer. Once per character, when you deploy Hux, Kylo, Phasma, or Snoke to a battleground, may take any one card from Used Pile into hand; reshuffle. [Immune to Alter.]",
                "Printed", "2016-06-29", "2021-12-18");
    }

    @Test
    public void BowToTheFirstOrderPrintedWorksAtAnyBattleground() {
        //Tatooine: Marketplace has no [Episode VII] icon
        for (String id : new String[]{"204_47o", "204_47"}) {
            var scn = start(Map.of(), Map.of("bow", id, "hux", "204_41", "used", "1_179"));
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bow"));
            scn.MoveCardsToDSHand(scn.GetDSCard("hux"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSActivateForceCheat(5);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("used"));
            scn.DSDeployCard(scn.GetDSCard("hux"));
            scn.DSChooseCard(scn.GetDSStartingLocation());
            boolean offered = offeredBefore(scn, scn.DS, scn.GetDSCard("bow"), "Take card into hand from Used Pile", scn::AwaitingLSDeployPhaseActions);
            assertEquals(id, id.equals("204_47o"), offered);
            if (offered) {
                scn.DSUseCardAction(scn.GetDSCard("bow"), "Take card into hand from Used Pile");
                stepUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("used")));
                scn.DSChooseCard(scn.GetDSCard("used"));
                stepUntil(scn, scn::AwaitingLSDeployPhaseActions);
                assertInHand(scn.GetDSCard("used"));
            }
        }
    }
}
