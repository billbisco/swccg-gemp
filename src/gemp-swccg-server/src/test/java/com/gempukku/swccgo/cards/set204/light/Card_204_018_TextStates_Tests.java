package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Escape Pod & We're Doomed (Virtual Set 4): 204_18o, the first printing (29 June 2016 to 3 September 2021).
 */
public class Card_204_018_TextStates_Tests {
    @Test
    public void EscapePodAndWereDoomedPrintedText() {
        assertTextState("204_18o", "Use 1 Force to [upload] a dejarik. OR For remainder of turn, you lose no Force to Cloud City Occupation, Rebel Base Occupation, Tatooine Occupation, That Thing's Operational, or You May Start Your Landing.",
                "Printed", "2016-06-29", "2021-09-03");
    }

    /** Does Light Side lose Force to You'll Be Dead! after playing the Interrupt? */
    private static boolean losesForceToYoullBeDead(String id) {
        var scn = start(Map.of("pod", id), Map.of("dead", "200_114", "st1", "1_194", "blaster", "1_317"));
        var dead = scn.GetDSCard("dead");
        scn.MoveCardsToDSSideOfTable(dead);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetDSCard("st1"), scn.GetDSCard("blaster"));
        scn.MoveCardsToLSHand(scn.GetLSCard("pod"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(dead));
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("pod"), "Prevent Force loss");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("pod"));
        int lost = scn.GetLSLostPileCount();
        if (!scn.DSCardActionAvailable(dead))
            return false;
        scn.DSUseCardAction(dead);
        stepUntil(scn, () -> scn.AwaitingLSControlPhaseActions());
        return scn.GetLSLostPileCount() > lost;
    }

    @Test
    public void EscapePodAndWereDoomedPrintedDoesNotStopYoullBeDead() {
        assertTrue(losesForceToYoullBeDead("204_18o"));
        assertFalse(losesForceToYoullBeDead("204_18"));
    }
}
