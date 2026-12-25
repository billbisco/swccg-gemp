package com.gempukku.swccgo.cards.set1103.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionModifier;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Red 5 (V), printed text of the slip: any pilot, any astromech; the rest needs Luke piloting. */
public class Card_1103_018_TextStates_Tests {
    @Test
    public void Red5PrintedTextTakesAnyPilotAndOneAstromechPerGameFromReserveDeck() {
        for (String id : new String[]{"1103_18o", "1103_18"}) {
            var scn = scenario("L:red5=" + id, "L:wedge=2_23", "L:r5=2_15", "L:second=2_15", "L:tatooine=1_127", "D:x=1_194");
            var red5 = scn.GetLSCard("red5");
            var wedge = scn.GetLSCard("wedge");
            var r5 = scn.GetLSCard("r5");
            var tatooine = scn.GetLSCard("tatooine");
            scn.StartGame();
            scn.MoveLocationToTable(tatooine);
            scn.MoveCardsToLocation(tatooine, red5);
            scn.MoveCardsToLSHand(wedge);
            toPhase(scn, scn.LS, Phase.DEPLOY, 12);
            boolean original = id.endsWith("o");
            scn.LSPlayCard(wedge);
            stepUntil(scn, () -> selectable(scn, scn.LS, scn.GetLSStartingLocation()));
            assertEquals(id, original, selectable(scn, scn.LS, red5));
            if (!original)
                continue;
            scn.LSChooseCard(red5);
            again(scn, scn.LS);
            assertTrue(scn.IsAboardAsPilot(red5, wedge));
            scn.MoveCardsToTopOfLSReserveDeck(r5);
            scn.LSUseCardAction(red5, "Deploy an astromech aboard");
            stepUntil(scn, () -> selectable(scn, scn.LS, r5));
            scn.LSChooseCard(r5);
            again(scn, scn.LS);
            assertTrue(scn.IsAboard(red5, r5));
            scn.MoveCardsToTopOfOwnLostPile(r5);
            scn.SkipToDSTurn();
            toPhase(scn, scn.LS, Phase.DEPLOY, 6);
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("second"));
            assertFalse("once per game", scn.LSCardActionAvailable(red5, "Deploy an astromech aboard"));
        }
    }

    @Test
    public void Red5PrintedTextCancelsGameTextForTheTurnAndIsImmuneOnlyWithLukePiloting() {
        for (String pilot : new String[]{"1_19", "2_23"}) {
            for (String id : new String[]{"1103_18o", "1103_18"}) {
                var scn = scenario("L:red5=" + id, "L:pilot=" + pilot, "L:tatooine=1_127", "D:tie=1_304");
                var red5 = scn.GetLSCard("red5");
                var tie = scn.GetDSCard("tie");
                var tatooine = scn.GetLSCard("tatooine");
                scn.StartGame();
                scn.MoveLocationToTable(tatooine);
                scn.MoveCardsToLocation(tatooine, red5, tie);
                scn.BoardAsPilot(red5, scn.GetLSCard("pilot"));
                boolean luke = pilot.equals("1_19");
                if (!luke && !id.endsWith("o"))
                    continue; // the current card takes no other pilot
                assertEquals(luke ? 6 : 0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), red5), 0.001);
                scn.SkipToLSTurn(Phase.BATTLE);
                scn.LSInitiateBattle(tatooine);
                stepUntil(scn, () -> scn.AwaitingLSWeaponsSegmentActions());
                assertEquals(luke, scn.LSCardActionAvailable(red5, "Cancel a starfighter's game text"));
                if (!luke)
                    continue;
                scn.ApplyAdHocModifier(new ImmuneToAttritionModifier(red5, tie, null));
                scn.LSUseCardAction(red5, "Cancel a starfighter's game text");
                scn.LSChooseCard(tie);
                stepUntil(scn, tie::isGameTextCanceled);
                stepUntil(scn, () -> scn.GetCurrentPhase() == Phase.MOVE);
                assertEquals(tatooine, tie.getAtLocation());
                assertEquals(id, id.endsWith("o"), tie.isGameTextCanceled());
            }
        }
    }
}
