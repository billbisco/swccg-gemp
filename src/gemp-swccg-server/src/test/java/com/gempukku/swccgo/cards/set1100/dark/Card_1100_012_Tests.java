package com.gempukku.swccgo.cards.set1100.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1100_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hour", "1_58");
                    put("alderaan", "1_121");
                    put("win", "11_32");
                    put("luke", "1_19");
                    put("tatooine", "1_127");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("shield", "1100_12");
                    put("starting", "13_69");
                    put("swindled", "11_91");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DoTheyHaveACodeClearanceStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("Do They Have A Code Clearance?", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.GRABBER);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SHIELDS, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DoTheyHaveACodeClearanceMayStackTheInterruptThatRetrievedForce() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");
        bothPlayersRetrieve(scn, 0);
        assertTrue(offered(scn, scn.DS, scn.GetDSCard("shield"), ""));
        scn.DSUseCardAction(shield);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(shield, scn.GetLSCard("win")));
        // the grab comes after the retrieval, so all three cards were retrieved
        assertEquals(2, scn.GetLSLostPileCount());
    }

    @Test
    public void DoTheyHaveACodeClearanceMayLeaveTheInterruptAlone() {
        var scn = GetScenario();
        bothPlayersRetrieve(scn, 0);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("win"));
        assertEquals(0, scn.GetStackedCards(scn.GetDSCard("shield")).size());
    }

    @Test
    public void DoTheyHaveACodeClearanceReducesOpponentsRetrievalByTheCardsHere() {
        var scn = GetScenario();
        bothPlayersRetrieve(scn, 2);
        scn.PassAllResponses();
        // five cards, one retrieved, and the Interrupt itself on top
        assertEquals(5, scn.GetLSLostPileCount());
    }

    @Test
    public void DoTheyHaveACodeClearanceDoesNotReduceYourOwnRetrieval() {
        var scn = GetScenario();
        bothPlayersRetrieve(scn, 2);
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void DoTheyHaveACodeClearanceDoesNotStackYourOwnInterrupt() {
        var scn = GetScenario();
        var swindled = scn.GetDSCard("swindled");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToDSHand(swindled);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.DSPlayCard(swindled);
        scn.PassAllResponsesUntil("Choose effect");
        scn.LSChoose("etrieve 1 Force");
        assertFalse(offered(scn, scn.DS, scn.GetDSCard("shield"), ""));
        assertInZone(Zone.TOP_OF_LOST_PILE, swindled);
    }

    @Test
    public void DoTheyHaveACodeClearanceMayStackTheUtinniEffectThatRetrievedForce() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");
        var hour = scn.GetLSCard("hour");
        var luke = scn.GetLSCard("luke");
        var alderaan = scn.GetLSCard("alderaan");
        var tatooine = scn.GetLSCard("tatooine");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        scn.MoveLocationToTable(alderaan);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, xwing);
        scn.BoardAsPilot(xwing, luke);
        scn.MoveCardsToLSHand(hour);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(hour);
        scn.LSChooseCard(alderaan);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(1, 5));
        scn.SkipToPhase(Phase.MOVE);
        scn.LSMoveCard(xwing, alderaan);
        assertTrue(offered(scn, scn.DS, scn.GetDSCard("shield"), ""));
        scn.DSUseCardAction(shield);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(shield, hour));
    }

    /** Passes optional responses until this response is offered to this player; false if there are none left. */
    private boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 80; i++) {
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().contains("ptional response")) {
                return false;
            }
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, text)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    /** Light Side plays Either Way, You Win and Dark Side makes both players retrieve: Light Side 3 Force, Dark Side 1. */
    private void bothPlayersRetrieve(VirtualTableScenario scn, int cardsHere) {
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        if (cardsHere > 0) {
            scn.StackCardsOn(shield, scn.GetLSFillerRange(11, 10 + cardsHere));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("win"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(1, 5));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1));
        scn.LSPlayCard(scn.GetLSCard("win"));
        scn.PassAllResponsesUntil("Choose effect");
        scn.DSChoose("etrieve 1 Force");
    }

    @Test
    public void DoTheyHaveACodeClearancePlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    @Test
    public void DoTheyHaveACodeClearancePlaysOnTableFromUnderAStartingEffectForFree() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");
        var starting = scn.GetDSCard("starting");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(starting);
        scn.StackCardsOn(starting, shield);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DrainDSForcePileTo(0);
        scn.DSUseCardAction(starting, "Defensive Shield");
        scn.DSChooseCard(shield);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }
}
