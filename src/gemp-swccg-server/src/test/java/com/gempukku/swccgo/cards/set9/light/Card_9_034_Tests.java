package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** I Feel The Conflict */
public class Card_9_034_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_34"); // I Feel The Conflict
                    put("luke", "1_19"); // Luke Skywalker
                    put("fodder", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IFeelTheConflictStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("I Feel The Conflict", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void IFeelTheConflictUsesTwoForceToDeployOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertTrue(scn.GetLSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void IFeelTheConflictStacksOneOpponentsLostForceEachTimePlayerWinsBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        var top = scn.GetTopOfDSReserveDeck();
        scn.DSPayForceLossFromReserveDeck();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), top));
        assertInZone(Zone.STACKED_FACE_DOWN, top);
        assertEquals(1, scn.GetStackedCards(scn.GetLSCard("card")).size());
    }

    @Test
    public void IFeelTheConflictDoesNothingWhenPlayerLosesBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("fodder"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(0, scn.GetStackedCards(scn.GetLSCard("card")).size());
    }

    @Test
    public void IFeelTheConflictAddsThreeToCrossOverAttemptsForEachStackedCard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        assertEquals(5, scn.game().getModifiersQuerying().getCrossoverAttemptTotal(scn.gameState(), scn.GetDSCard("vader"), 5), scn.epsilon);
        scn.StackCardsFaceDownOn(scn.GetLSCard("card"), scn.GetDSCard("trooper"), scn.GetLSCard("fodder"));
        assertEquals(11, scn.game().getModifiersQuerying().getCrossoverAttemptTotal(scn.gameState(), scn.GetDSCard("vader"), 5), scn.epsilon);
    }
}
