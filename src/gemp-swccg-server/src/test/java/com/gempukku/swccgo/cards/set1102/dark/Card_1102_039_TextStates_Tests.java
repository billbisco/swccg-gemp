package com.gempukku.swccgo.cards.set1102.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Kitik Keed'kak (V), printed text of the slip: not aboard any starship. */
public class Card_1102_039_TextStates_Tests {
    @Test
    public void KitikKeedkakPrintedTextMayNotDeployAboardACapitalStarship() {
        for (String id : new String[]{"1102_39o", "1102_39"}) {
            var scn = scenario("D:kitik=" + id, "D:devastator=1_301", "D:tatooine=1_289", "L:x=1_28");
            var kitik = scn.GetDSCard("kitik");
            var devastator = scn.GetDSCard("devastator");
            var tatooine = scn.GetDSCard("tatooine");
            scn.StartGame();
            scn.MoveLocationToTable(tatooine);
            scn.MoveCardsToLocation(tatooine, devastator);
            scn.MoveCardsToDSHand(kitik);
            toPhase(scn, scn.DS, Phase.DEPLOY, 8);
            assertTrue(scn.DSCardPlayAvailable(kitik));
            scn.DSPlayCard(kitik);
            stepUntil(scn, () -> selectable(scn, scn.DS, scn.GetDSStartingLocation()));
            assertEquals(id, !id.endsWith("o"), selectable(scn, scn.DS, devastator));
        }
    }

    @Test
    public void KitikKeedkakPrintedTextMayNotBoardACapitalStarship() {
        for (String id : new String[]{"1102_39o", "1102_39"}) {
            var scn = scenario("D:kitik=" + id, "D:devastator=1_301", "D:tatooine=1_289", "L:x=1_28");
            var tatooine = scn.GetDSCard("tatooine");
            scn.StartGame();
            scn.MoveLocationToTable(tatooine);
            scn.MoveCardsToLocation(tatooine, scn.GetDSCard("devastator"), scn.GetDSCard("kitik"));
            scn.SkipToPhase(Phase.MOVE);
            assertEquals(id, !id.endsWith("o"), offered(scn, scn.DS, "Embark"));
        }
    }
}
