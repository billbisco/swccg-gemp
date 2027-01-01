package com.gempukku.swccgo.cards.set206.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.forceUsed;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Vader's Custom TIE (V) (Virtual Set 6): 206_14o, the first printing (14 April 2017 to 12 May 2020).
 */
public class Card_206_014_TextStates_Tests {
    @Test
    public void VadersCustomTIEPrintedText() {
        assertTextState("206_14o", "May add 1 pilot. Non-[Set 0] Vader deploys -2 aboard. While Vader piloting, immune to attrition < 5 and once per battle, may cancel game text of opponent's pilot aboard a starfighter here.",
                "Printed", "2017-04-14", "2020-05-12");
    }

    private static int costAboard(String id, String vaderId) {
        var scn = start(Map.of(), Map.of("custom", id, "vader", vaderId, "yavin4", "1_296"));
        scn.MoveLocationToTable(scn.GetDSCard("yavin4"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("custom"));
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int used = forceUsed(scn, scn.DS, () -> {
            scn.DSDeployCard(scn.GetDSCard("vader"));
            scn.DSChooseCard(scn.GetDSCard("custom"));
            stepUntil(scn, scn::AwaitingLSDeployPhaseActions);
        });
        assertTrue(scn.IsAboard(scn.GetDSCard("custom"), scn.GetDSCard("vader")));
        return used;
    }

    @Test
    public void VadersCustomTIEPrintedDoesNotHelpTheSetZeroVader() {
        assertEquals(4, costAboard("206_14o", "1_168"));
        assertEquals(costAboard("206_14", "200_78") + 2, costAboard("206_14o", "200_78"));
    }

    @Test
    public void VadersCustomTIEPrintedCancelsGameTextOfAnyOpponentsStarfighterPilot() {
        //test1: Luke (ability 4) piloting a starfighter only by the first text; test2: no passenger; test3: no capital starship pilot; test4: once per battle
        var scn = start(new HashMap<>() {{
                    put("falcon", "1_143");
                    put("xwing", "1_146");
                    put("corvette", "1_140");
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("pilot", "1_27");
                }}, Map.of("custom", "206_14o", "vader", "1_168", "yavin4", "1_296"));
        var yavin4 = scn.GetDSCard("yavin4");
        var custom = scn.GetDSCard("custom");
        scn.MoveLocationToTable(yavin4);
        scn.MoveCardsToLocation(yavin4, custom, scn.GetLSCard("falcon"), scn.GetLSCard("xwing"), scn.GetLSCard("corvette"));
        scn.BoardAsPilot(custom, scn.GetDSCard("vader"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("leia"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("pilot"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(yavin4);
        stepUntil(scn, scn::AwaitingDSWeaponsSegmentActions);
        scn.DSUseCardAction(custom, "Cancel a pilot's game text");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("han"), scn.GetLSCard("luke"))); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("leia"), scn.GetLSCard("pilot"), scn.GetDSCard("vader"))); //test2, test3
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isGameTextCanceled());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(custom, "Cancel")); //test4
    }
}
