package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.forceUsed;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static org.junit.Assert.assertEquals;

/**
 * Senator Mon Mothma (Virtual Set 4): 204_10o, the first printing (29 June 2016 to 8 December 2019).
 */
public class Card_204_010_TextStates_Tests {
    @Test
    public void SenatorMonMothmaPrintedText() {
        assertTextState("204_10o", "Agenda: rebellion. Deploys free aboard your capital starship. Once per turn, while in a senate majority (or Stolen Data Tapes on table), may take your just drawn battle destiny into hand. Once per game, may [download] Chandrila.",
                "Printed", "2016-06-29", "2019-12-08");
    }

    @Test
    public void SenatorMonMothmaPrintedDeploysFreeAboardYourCapitalStarship() {
        //test1: aboard a capital starship; test2: elsewhere for 3
        for (String id : new String[]{"204_10o", "204_10"}) {
            for (boolean aboard : new boolean[]{true, false}) {
                var scn = start(Map.of("mothma", id, "corvette", "1_140", "yavin4", "1_135"), Map.of());
                scn.MoveLocationToTable(scn.GetLSCard("yavin4"));
                scn.MoveCardsToLocation(scn.GetLSCard("yavin4"), scn.GetLSCard("corvette"));
                scn.MoveCardsToLSHand(scn.GetLSCard("mothma"));
                scn.SkipToLSTurn();
                scn.LSActivateForceCheat(5);
                scn.SkipToPhase(Phase.DEPLOY);
                int used = forceUsed(scn, scn.LS, () -> {
                    scn.LSDeployCard(scn.GetLSCard("mothma"));
                    scn.LSChooseCard(aboard ? scn.GetLSCard("corvette") : scn.GetLSStartingLocation());
                    stepUntil(scn, () -> scn.AwaitingDSDeployPhaseActions());
                });
                assertEquals(aboard, scn.IsAboard(scn.GetLSCard("corvette"), scn.GetLSCard("mothma")));
                assertEquals(id, aboard ? (id.equals("204_10o") ? 0 : 2) : 3, used);
            }
        }
    }
}
