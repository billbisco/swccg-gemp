package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.isInZone;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.offeredBefore;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.step;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * They're Tracking Us (V) (Virtual Set 7): 207_14o, the first printing (13 July 2017 to 22 June 2021).
 */
public class Card_207_014_TextStates_Tests {
    @Test
    public void TheyreTrackingUsPrintedText() {
        var card = assertTextState("207_14o", "Cancel Program Trap; droid it was deployed on may be taken into owner's hand. [Immune to Sense.] OR Add or subtract 1 from opponent's just drawn destiny. OR Activate 1 Force.",
                "Printed", "2017-07-13", "2021-06-22");
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), 0.001);
    }

    @Test
    public void TheyreTrackingUsPrintedCancelsProgramTrapAndMayReturnTheDroid() {
        //test1: canceled, and the droid (opponent's own or yours) goes to its owner's hand; test2: or stays; test3: Used Interrupt
        for (boolean yourDroid : new boolean[]{true, false}) {
            for (boolean take : new boolean[]{true, false}) {
                var scn = start(Map.of("tracking", "207_14o", "ls5", "1_4"), Map.of("trap", "2_124", "dsdroid", "1_183"));
                var droid = yourDroid ? scn.GetLSCard("ls5") : scn.GetDSCard("dsdroid");
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), droid);
                scn.AttachCardsTo(droid, scn.GetDSCard("trap"));
                scn.MoveCardsToLSHand(scn.GetLSCard("tracking"));
                scn.SkipToLSTurn(Phase.CONTROL);
                scn.LSPlayCard(scn.GetLSCard("tracking"), "Cancel Program Trap");
                for (int i = 0; i < 20 && !scn.LSDecisionAvailable("into owner's hand"); ++i) {
                    if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetDSCard("trap")))
                        scn.LSChooseCard(scn.GetDSCard("trap"));
                    else
                        step(scn);
                }
                assertInZone(Zone.LOST_PILE, scn.GetDSCard("trap"));
                if (take)
                    scn.LSChooseYes();
                else
                    scn.LSChooseNo();
                stepUntil(scn, () -> scn.AwaitingLSControlPhaseActions() || scn.AwaitingDSControlPhaseActions());
                if (take)
                    assertInHand(droid); //test1
                else
                    assertAtLocation(scn.GetDSStartingLocation(), droid); //test2
                assertInZone(Zone.USED_PILE, scn.GetLSCard("tracking")); //test3
            }
        }
    }

    @Test
    public void TheyreTrackingUsPrintedDoesNotCancelOverwhelmed() {
        for (String id : new String[]{"207_14o", "207_14"}) {
            var scn = start(Map.of("tracking", id, "xwing", "1_146", "yavin4", "1_135", "pilot", "1_27"), Map.of("overwhelmed", "7_258", "devastator", "1_301", "destroyer", "1_302", "executor", "4_167"));
            var yavin4 = scn.GetLSCard("yavin4");
            scn.MoveLocationToTable(yavin4);
            scn.MoveCardsToLocation(yavin4, scn.GetLSCard("xwing"), scn.GetDSCard("devastator"), scn.GetDSCard("destroyer"), scn.GetDSCard("executor"));
            scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("pilot"));
            scn.MoveCardsToLSHand(scn.GetLSCard("tracking"));
            scn.MoveCardsToDSHand(scn.GetDSCard("overwhelmed"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSActivateForceCheat(6);
            for (Phase phase : new Phase[]{Phase.CONTROL, Phase.DEPLOY, Phase.BATTLE, Phase.MOVE}) {
                scn.SkipToPhase(phase);
                if (scn.DSCardPlayAvailable(scn.GetDSCard("overwhelmed")))
                    break;
            }
            scn.DSPlayCard(scn.GetDSCard("overwhelmed"));
            for (int i = 0; i < 10 && !scn.DSHasCardChoiceAvailable(yavin4); ++i)
                step(scn);
            scn.DSChooseCard(yavin4);
            scn.DSChooseCard(scn.GetLSCard("xwing"));
            assertEquals(id, id.equals("207_14"), offeredBefore(scn, scn.LS, scn.GetLSCard("tracking"), "Cancel", () -> isInZone(scn.GetDSCard("overwhelmed"), Zone.LOST_PILE) || isInZone(scn.GetDSCard("overwhelmed"), Zone.USED_PILE)));
        }
    }
}
