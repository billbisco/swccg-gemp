package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.*;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 217_14 against the current card. */
public class Card_217_014_TextStates_Tests {
    @Test
    public void CloseTheBlastDoorsPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards(), cards("card", "217_14o"));
        var card = scn.GetDSCard("card").getBlueprint();
        assertTextState(card, "217_14", "Printed", LocalDate.of(2021, 12, 21),
                "Deploy on table. Rebel Barrier is a Lost Interrupt. If opponent just canceled a battle (or just moved a character, starship, or vehicle away from a battle), opponent loses 1 Force. If Landing Claw just lost, place it out of play.");
        assertEquals(5, card.getDestiny(), 0.01);
        assertEquals(Title.Blast_Door_Controls, card.getTitle());
        assertEquals("Close The Blast Doors!", card.getDisplayTitle());
        assertTrue(card.getLore().startsWith("Imperial stormtroopers adopt strict security measures."));
        scn.BlueprintIconCheck(card, List.of(Icon.EFFECT, Icon.VIRTUAL_SET_17));
    }

    @Test
    public void CloseTheBlastDoorsPrintedMakesRebelBarrierALostInterruptWithoutCancelingIt() {
        for (String id : new String[]{"217_14o", "217_14", "none"}) {
            var scn = started(cards("barrier", "1_105"), cards("effect", id.equals("none") ? "1_194" : id, "trooper", "1_194"));
            if (!id.equals("none"))
                scn.MoveCardsToSideOfTable(scn.GetDSCard("effect"));
            scn.MoveCardsToHand(scn.GetLSCard("barrier"), scn.GetDSCard("trooper"));
            ready(scn, DS, 4, Phase.DEPLOY);
            scn.EnsureLSForcePile(2);
            scn.DSDeployCard(scn.GetDSCard("trooper"));
            choose(scn, DS, scn.GetDSStartingLocation());
            passUntil(scn, LS, scn.GetLSCard("barrier"), "");
            scn.LSPlayCard(scn.GetLSCard("barrier"));
            settle(scn);
            assertInZone(id.equals("none") ? Zone.USED_PILE : Zone.LOST_PILE, scn.GetLSCard("barrier"));
            stepTo(scn, DS, Phase.MOVE);
            scn.EnsureDSForcePile(3);
            // Prevented from moving unless Rebel Barrier was canceled
            assertEquals(!id.equals("217_14"), scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), scn.GetDSCard("trooper")));
        }
    }

    @Test
    public void CloseTheBlastDoorsPrintedPlacesAJustLostLandingClawOutOfPlay() {
        for (String id : new String[]{"217_14o", "217_14"}) {
            var scn = started(cards("claw", "4_11", "xwing", "1_146", "tibrin", "6_87"), cards("effect", id));
            var claw = scn.GetLSCard("claw");
            scn.MoveCardsToSideOfTable(scn.GetDSCard("effect"));
            scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
            scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"));
            scn.AttachCardsTo(scn.GetLSCard("xwing"), claw);
            stepTo(scn, DS, Phase.CONTROL);
            scn.DSExecuteAdHocEffect(scn.GetDSCard("effect"), new com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect(
                    new com.gempukku.swccgo.logic.actions.TopLevelGameTextAction(scn.GetDSCard("effect"), DS, scn.GetDSCard("effect").getCardId()), claw));
            settle(scn);
            assertInZone(id.equals("217_14o") ? Zone.OUT_OF_PLAY : Zone.LOST_PILE, claw);
        }
    }

    @Test
    public void CloseTheBlastDoorsPrintedCostsOneForceForMovingAwayFromABattle() {
        // Narrow Escape moves characters away from a battle; only the current text cancels it
        for (String id : new String[]{"217_14o", "217_14"}) {
            var scn = started(cards("escape", "1_98", "rebel", "1_19", "cantina", "1_128", "eisley", "1_133"), cards("effect", id, "vader", "1_168"));
            scn.MoveCardsToSideOfTable(scn.GetDSCard("effect"));
            scn.MoveLocationToTable(scn.GetLSCard("cantina"));
            scn.MoveLocationToTable(scn.GetLSCard("eisley"));
            scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("rebel"), scn.GetDSCard("vader"));
            scn.MoveCardsToHand(scn.GetLSCard("escape"));
            ready(scn, LS, 4, Phase.DRAW);
            ready(scn, DS, 4, Phase.BATTLE);
            int life = scn.GetLSLifeForceRemaining();
            scn.DSInitiateBattle(scn.GetLSCard("cantina"));
            passUntil(scn, LS, scn.GetLSCard("escape"), "");
            scn.LSPlayCard(scn.GetLSCard("escape"));
            for (int i = 0; i < 40 && !scn.CardsAtLocation(scn.GetLSCard("eisley"), scn.GetLSCard("rebel")) && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
                if (mayChoose(scn, LS, scn.GetLSCard("eisley"))) scn.LSChooseCard(scn.GetLSCard("eisley"));
                else step(scn);
            }
            assertEquals(id.equals("217_14o"), scn.CardsAtLocation(scn.GetLSCard("eisley"), scn.GetLSCard("rebel")));
            if (id.equals("217_14o")) {
                for (int i = 0; i < 20 && scn.IsActiveBattle() && !scn.AwaitingLSForceLossPayment(); i++)
                    step(scn);
                assertTrue(scn.AwaitingLSForceLossPayment());
            }
            assertTrue(life >= scn.GetLSLifeForceRemaining());
        }
    }
}
