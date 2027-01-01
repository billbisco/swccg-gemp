package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Understand Art, Understand A Species */
public class Card_219_024_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hole", "210_7"); // Ancient Watering Hole
                    put("guard", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "219_24"); // Understand Art, Understand A Species
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("art", "219_20"); // Thrawn's Art Collection
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void UnderstandArtUnderstandASpeciesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Understand Art, Understand A Species", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_19);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side wins a battle with the given character against a Rebel Trooper. */
    private void WinBattle(VirtualTableScenario scn, PhysicalCardImpl character) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), character, scn.GetLSCard("guard"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.SkipBattleDestinyDraws(false);
    }

    @Test
    public void UnderstandArtUnderstandASpeciesMakesOpponentLoseOneForceWhenImperialLeaderJustWonBattle() {
        var scn = GetScenario();
        scn.StartGame();
        WinBattle(scn, scn.GetDSCard("tarkin"));
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(scn.GetDSCard("card"), "Make opponent lose 1 Force");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayForceLossFromReserveDeck();
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void UnderstandArtUnderstandASpeciesStacksLostForceOnThrawnsArtCollection() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("art"));
        WinBattle(scn, scn.GetDSCard("tarkin"));
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(scn.GetDSCard("card"), "Make opponent lose (and stack) 1 Force");
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount());
        assertEquals(1, scn.GetStackedCards(scn.GetDSCard("art")).size());
    }

    @Test
    public void UnderstandArtUnderstandASpeciesMayNotBePlayedWhenImperialWhoIsNotLeaderWonBattle() {
        var scn = GetScenario();
        scn.StartGame();
        WinBattle(scn, scn.GetDSFiller(1));
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("ptional responses"); i++) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("card")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInHand(scn.GetDSCard("card"));
    }

    @Test
    public void UnderstandArtUnderstandASpeciesSuspendsAncientWateringHoleForRemainderOfTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("hole"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("card"), "Suspend Ancient Watering Hole");
        scn.DSChooseCard(scn.GetLSCard("hole"));
        scn.PassAllResponses();
        assertFalse(scn.IsCardActive(scn.GetLSCard("hole")));
        scn.SkipToPhase(Phase.DRAW);
        assertFalse(scn.IsCardActive(scn.GetLSCard("hole")));
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertTrue(scn.IsCardActive(scn.GetLSCard("hole")));
    }

    @Test
    public void UnderstandArtUnderstandASpeciesRetrievesOneForceAndMakesOpponentLoseOneForceOnlyWithFourArtworkCards() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("art"));
        scn.StackCardsOn(scn.GetDSCard("art"), scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        scn.DSPass();
        scn.StackCardsOn(scn.GetDSCard("art"), scn.GetLSFiller(4));
        scn.LSPass();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("card"), "Retrieve 1 Force");
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
        assertEquals(1, scn.GetLSLostPileCount());
    }
}
