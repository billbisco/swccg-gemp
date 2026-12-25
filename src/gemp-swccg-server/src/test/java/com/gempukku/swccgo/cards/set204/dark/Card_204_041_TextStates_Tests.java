package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * General Hux (Virtual Set 4): 204_41o, the first printing (29 June 2016 to 31 May 2019).
 */
public class Card_204_041_TextStates_Tests {
    @Test
    public void GeneralHuxPrintedText() {
        assertTextState("204_41o", "[Pilot] 3. Deploys -2 aboard Finalizer. Your First Order characters and [First Order] starships are destiny +1. Once per game, may [upload] Strategic Reserves or a First Order stormtrooper.",
                "Printed", "2016-06-29", "2019-05-31");
    }

    @Test
    public void GeneralHuxPrintedMayAlsoTakeStrategicReserves() {
        for (String id : new String[]{"204_41o", "204_41"}) {
            var scn = start(Map.of(), Map.of("hux", id, "reserves", "7_242", "fost", "204_40"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("hux"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("reserves"), scn.GetDSCard("fost"));
            scn.DSUseCardAction(scn.GetDSCard("hux"), "Take card into hand");
            assertTrue(id, scn.DSHasCardChoiceAvailable(scn.GetDSCard("fost")));
            assertEquals(id, id.equals("204_41o") ? 2 : 1, scn.DSGetSelectableCount());
            var card = scn.GetDSCard(id.equals("204_41o") ? "reserves" : "fost");
            scn.DSChooseCard(card);
            stepUntil(scn, scn::AwaitingLSControlPhaseActions);
            assertInHand(card);
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("hux"), "Take card into hand"));
        }
    }
}
