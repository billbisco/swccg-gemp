package com.gempukku.swccgo.cards.set206.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.forceUsed;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Veers (V) (Virtual Set 6): 206_11o, the first printing (14 April 2017 to 12 May 2020).
 */
public class Card_206_011_TextStates_Tests {
    @Test
    public void VeersPrintedText() {
        assertTextState("206_11o", "[Pilot] 3. Leader. Once per game, if at a Hoth location, may [upload] Prepare For A Surface Attack, a [Hoth] combat vehicle, or an exterior marker site.",
                "Printed", "2017-04-14", "2020-05-12");
    }

    private static VirtualTableScenario table(String id) {
        var scn = start(Map.of(), Map.of("veers", id, "prepare", "13_82", "blizzard1", "3_154", "plains", "3_148", "atst", "8_170", "docking", "3_147"));
        scn.MoveLocationToTable(scn.GetDSCard("docking")); // Hoth: Echo Docking Bay
        return scn;
    }

    @Test
    public void VeersPrintedTakesACardOnceIfAtAHothLocation() {
        //test1: not elsewhere; test2: Prepare For A Surface Attack, Blizzard 1 ([Hoth]) or Ice Plains, not an [Endor] AT-ST; test3: once per game
        var scn = table("206_11o");
        var veers = scn.GetDSCard("veers");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), veers);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(veers, "Take card into hand")); //test1
        scn.MoveCardsToLocation(scn.GetDSCard("docking"), veers);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("prepare"), scn.GetDSCard("blizzard1"), scn.GetDSCard("plains"), scn.GetDSCard("atst"));
        scn.DSUseCardAction(veers, "Take card into hand");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("prepare"), scn.GetDSCard("blizzard1"), scn.GetDSCard("plains"))); //test2
        assertEquals(3, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("blizzard1"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("blizzard1"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(veers, "Take card into hand")); //test3
    }

    @Test
    public void VeersPrintedDoesNothingFromHand() {
        for (String id : new String[]{"206_11o", "206_11"}) {
            var scn = table(id);
            scn.MoveCardsToDSHand(scn.GetDSCard("veers"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSActivateForceCheat(10);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, id.equals("206_11"), scn.DSCardActionAvailable(scn.GetDSCard("veers"), "Reveal"));
        }
    }

    @Test
    public void VeersPrintedPaysToDeployAboardBlizzard1() {
        for (String id : new String[]{"206_11o", "206_11"}) {
            var scn = table(id);
            scn.MoveCardsToLocation(scn.GetDSCard("docking"), scn.GetDSCard("blizzard1"));
            scn.MoveCardsToDSHand(scn.GetDSCard("veers"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSActivateForceCheat(5);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, id.equals("206_11o") ? 3 : 0, forceUsed(scn, scn.DS, () -> {
                scn.DSDeployCard(scn.GetDSCard("veers"));
                scn.DSChooseCard(scn.GetDSCard("blizzard1"));
                stepUntil(scn, scn::AwaitingLSDeployPhaseActions);
            }));
            assertTrue(scn.IsAboard(scn.GetDSCard("blizzard1"), scn.GetDSCard("veers")));
        }
    }
}
