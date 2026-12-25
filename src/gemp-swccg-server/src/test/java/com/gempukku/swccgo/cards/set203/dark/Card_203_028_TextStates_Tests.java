package com.gempukku.swccgo.cards.set203.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.forceUsed;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static org.junit.Assert.assertEquals;

/**
 * Ortugg (V) (Virtual Set 3): 203_28o, the first printing (4 December 2015 to 30 December 2024).
 */
public class Card_203_028_TextStates_Tests {
    @Test
    public void OrtuggPrintedText() {
        assertTextState("203_28o", "While at a Jabba's Palace site, your other Gamorreans are deploy -1 and forfeit +3. Permanent weapon is •Ortugg's Ax (may target a character or creature for free; draw destiny; target hit, and its forfeit = 0, if destiny +1 > defense value).",
                "Printed", "2015-12-04", "2024-12-30");
    }

    @Test
    public void OrtuggPrintedHelpsYourOtherGamorreansWhileAtAJabbasPalaceSite() {
        //test1: at a Jabba's Palace site; test2: elsewhere; test3: the current card needs Ortugg to be your Rep
        for (String id : new String[]{"203_28o", "203_28"}) {
            var scn = start(Map.of(), Map.of("ortugg", id, "guard", "6_105", "palace", "6_162"));
            var guard = scn.GetDSCard("guard");
            int forfeit = Math.round(guard.getBlueprint().getForfeit());
            scn.MoveLocationToTable(scn.GetDSCard("palace"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ortugg"), guard);
            assertEquals(forfeit, scn.GetForfeit(guard)); //test2
            scn.MoveCardsToLocation(scn.GetDSCard("palace"), scn.GetDSCard("ortugg"));
            assertEquals(id, forfeit + (id.equals("203_28o") ? 3 : 0), scn.GetForfeit(guard)); //test1, test3
            int deploy = Math.round(guard.getBlueprint().getDeployCost());
            scn.MoveCardsToDSHand(guard);
            scn.DSActivateForceCheat(6);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, deploy - (id.equals("203_28o") ? 1 : 0), forceUsed(scn, scn.DS, () -> scn.DSDeployCardAndPassResponses(guard, scn.GetDSCard("palace"))));
        }
    }
}
