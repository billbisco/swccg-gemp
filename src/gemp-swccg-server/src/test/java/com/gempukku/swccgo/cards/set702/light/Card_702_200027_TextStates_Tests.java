package com.gempukku.swccgo.cards.set702.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/** Goldenrod (Virtual Set D, former id 200_27): the first published text (702_200027o) against the last one (702_200027). */
public class Card_702_200027_TextStates_Tests extends ModernTextStateSupport {
    @Test
    public void GoldenrodOriginalText() {
        identity("702_200027o", "Printed", "Plays on table. For opponent to deploy a character, starship, or vehicle for free (except by that card's own game text), opponent must first use 2 Force.",
                Icon.DEFENSIVE_SHIELD, Icon.REFLECTIONS_III, Icon.VIRTUAL_DEFENSIVE_SHIELD);
    }

    /** Dark Side's first turn with They Must Never Again Leave This City: Executor deploys for free to Bespin. */
    private Integer executorCost(String id, int force) {
        var scn = table(cards("shield=702_200027o", "last=702_200027"), cards("city=13_91", "executor=4_167", "bespin=5_164"));
        if (id != null) scn.MoveCardsToLSSideOfTable(scn.GetLSCard(id));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("city"));
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        scn.MoveCardsToDSHand(scn.GetDSCard("executor"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals("last".equals(id), scn.GetDSCard("city").isSuspended());
        if (!scn.DSDeployAvailable(scn.GetDSCard("executor"))) return null;
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("executor"));
        scn.DSChooseCard(scn.GetDSCard("bespin"));
        settle(scn);
        assertAtLocation(scn.GetDSCard("bespin"), scn.GetDSCard("executor"));
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void GoldenrodOriginalOnlyCostsTwoForceInOpponentsFirstTurn() {
        //test1: 0 without the shield; test2: 2 with the original; test3: not with 1 Force; test4: the last text suspends the Effect
        assertEquals(Integer.valueOf(0), executorCost(null, 3)); //test1
        assertEquals(Integer.valueOf(2), executorCost("shield", 3)); //test2
        assertNull(executorCost("shield", 1)); //test3
        assertNull(executorCost("last", 3)); //test4
    }
}
