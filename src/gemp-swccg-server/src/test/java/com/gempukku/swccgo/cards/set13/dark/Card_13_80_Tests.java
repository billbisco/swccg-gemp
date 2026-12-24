package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_80_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("twin1", "1_46");
                    put("twin2", "1_46");
                    put("other", "1_28");
                    put("sando", "13_41");
                }},
                new HashMap<>() {{
                    put("opee", "13_80");
                    put("trooper", "1_194");
                    put("dssando", "13_85");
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
    public void OpeeSeaKillerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("opee").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    @Test
    public void OpeeSeaKillerDeploysOnTableAndIsImmuneToAlter() {
        var scn = GetScenario();
        var opee = scn.GetDSCard("opee");

        scn.StartGame();
        scn.MoveCardsToDSHand(opee);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(opee);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, opee);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), opee, Title.Alter));
    }

    @Test
    public void OpeeSeaKillerCancelsSandoAquaMonsterOnTableOfEitherPlayer() {
        var scn = GetScenario();
        var sando = scn.GetLSCard("sando");
        var opee = scn.GetDSCard("opee");
        var dssando = scn.GetDSCard("dssando");

        scn.StartGame();
        scn.MoveCardsToDSHand(opee);
        scn.MoveCardsToLSSideOfTable(sando);
        scn.MoveCardsToDSSideOfTable(dssando);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(opee);
        scn.PassAllResponses();
        scn.DSChooseCard(sando);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, sando, dssando);
        assertInZone(Zone.SIDE_OF_TABLE, opee);
    }

    @Test
    public void OpeeSeaKillerCancelsSandoAquaMonsterBeingDeployed() {
        var scn = GetScenario();
        var sando = scn.GetLSCard("sando");
        var opee = scn.GetDSCard("opee");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(opee);
        scn.MoveCardsToLSHand(sando);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(sando);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, sando);
    }

    private void LSDrawsBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl destiny) {
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.MoveCardsToTopOfLSReserveDeck(destiny);
        scn.SkipToPowerSegment();
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("Do you want to draw 1 battle destiny?"));
        scn.LSChooseYes();
    }

    @Test
    public void OpeeSeaKillerPlacesOpponentsJustDrawnBattleDestinyFaceUpHere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var twin1 = scn.GetLSCard("twin1");
        var opee = scn.GetDSCard("opee");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(opee);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, trooper);
        LSDrawsBattleDestiny(scn, twin1);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(opee));
        scn.DSUseCardAction(opee, "Stack battle destiny here");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(opee, twin1));
        assertEquals(Zone.STACKED, twin1.getZone());
    }

    @Test
    public void OpeeSeaKillerMayDeclineToPlaceBattleDestinyHere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var twin1 = scn.GetLSCard("twin1");
        var opee = scn.GetDSCard("opee");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(opee);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, trooper);
        LSDrawsBattleDestiny(scn, twin1);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(opee));
        scn.PassAllResponses();
        assertEquals(0, scn.GetStackedCards(opee).size());
        assertInZone(Zone.USED_PILE, twin1);
    }

    @Test
    public void OpeeSeaKillerDoesNotPlaceASecondBattleDestinyWhileACardIsHere() {
        var scn = GetScenario();
        //test1: no choice and no loss for a different card title
        var luke = scn.GetLSCard("luke");
        var twin1 = scn.GetLSCard("twin1");
        var other = scn.GetLSCard("other");
        var opee = scn.GetDSCard("opee");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(opee);
        scn.StackCardsOn(opee, twin1);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, trooper);
        LSDrawsBattleDestiny(scn, other);
        PassResponsesUntil(scn, () -> scn.DSDecisionAvailable("DESTINY_DRAWN"));
        assertFalse(scn.DSCardActionAvailable(opee)); //test1
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(opee, twin1));
        assertEquals(1, scn.GetStackedCards(opee).size());
        assertInZone(Zone.USED_PILE, other);
    }

    @Test
    public void OpeeSeaKillerPlacesBothCardsInOpponentsLostPileWhenTitlesMatch() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var twin1 = scn.GetLSCard("twin1");
        var twin2 = scn.GetLSCard("twin2");
        var opee = scn.GetDSCard("opee");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(opee);
        scn.StackCardsOn(opee, twin1);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, trooper);
        LSDrawsBattleDestiny(scn, twin2);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose card to put on Lost Pile");
        scn.DSChooseCard(twin1);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, twin1, twin2);
        assertTrue(scn.GetLSLostPile().contains(twin1));
        assertTrue(scn.GetLSLostPile().contains(twin2));
        assertEquals(0, scn.GetStackedCards(opee).size());
    }
}
