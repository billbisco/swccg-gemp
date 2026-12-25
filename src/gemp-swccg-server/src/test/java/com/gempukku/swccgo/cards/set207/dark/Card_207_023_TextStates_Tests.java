package com.gempukku.swccgo.cards.set207.dark;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.forceUsed;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Savage Opress (Virtual Set 7): 207_23o, the first printing (13 July 2017 to 21 April 2022).
 */
public class Card_207_023_TextStates_Tests {
    @Test
    public void SavageOpressPrintedText() {
        var card = assertTextState("207_23o", "Deploys -1 for each other Sith character here (limit -4). Once per game, may exchange a card in hand with a Sith character in Lost Pile. Immune to attrition < 3.",
                "Printed", "2017-07-13", "2022-04-21");
        assertEquals(1, card.getDestiny(), 0.001);
        assertEquals(8, card.getDeployCost(), 0.001);
        assertEquals(8, card.getPower(), 0.001);
        assertEquals(4, card.getAbility(), 0.001);
        assertEquals(5, card.getForfeit(), 0.001);
        assertEquals("Dathomirian assassin.", card.getLore());
        assertTrue(card.hasKeyword(Keyword.ASSASSIN));
    }

    /** Force used to deploy him with this many Sith characters at his site and one at another site. */
    private static int cost(String id, int here) {
        var scn = start(Map.of(), new HashMap<>() {{
            put("savage", id);
            put("here1", "11_54"); // Darth Maul
            put("here2", "221_8");
        }});
        var site = scn.GetDSStartingLocation();
        assertTrue(Filters.Sith.accepts(scn.game(), scn.GetDSCard("here1")));
        assertTrue(Filters.Sith.accepts(scn.game(), scn.GetDSCard("here2")));
        if (here >= 1)
            scn.MoveCardsToLocation(site, scn.GetDSCard("here1"));
        if (here >= 2)
            scn.MoveCardsToLocation(site, scn.GetDSCard("here2"));
        else
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("here2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("savage"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        return forceUsed(scn, scn.DS, () -> scn.DSDeployCardAndPassResponses(scn.GetDSCard("savage"), site));
    }

    @Test
    public void SavageOpressPrintedDeploysForLessForOtherSithAtHisLocationOnly() {
        //test1: a Sith elsewhere does not count; test2: one or two here; test3: the current card is deploy 6 and counts all on table
        assertEquals(8, cost("207_23o", 0)); //test1
        assertEquals(7, cost("207_23o", 1)); //test2
        assertEquals(6, cost("207_23o", 2));
        assertEquals(5, cost("207_23", 0)); //test3
        assertEquals(4, cost("207_23", 1));
    }
}
