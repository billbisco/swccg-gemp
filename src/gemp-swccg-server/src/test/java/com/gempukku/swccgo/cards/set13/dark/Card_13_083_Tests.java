package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Qui-Gon's End */
public class Card_13_083_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "12_16"); // Master Qui-Gon
                    put("obi", "13_33"); // Obi-Wan Kenobi, Jedi Knight
                    put("hallway", "14_51"); // Naboo: Theed Palace Hallway
                    put("luke", "1_19"); // Luke Skywalker
                    put("control", "4_48"); // Control
                }},
                new HashMap<>() {{
                    put("card", "13_83"); // Qui-Gon's End
                    put("maul", "11_54"); // Darth Maul
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void QuiGonsEndStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Qui-Gon's End", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
    }

    /** Maul and the given Jedi are at the Theed Palace Hallway and your Objective lets Maul initiate lightsaber combat in your move phase. */
    private VirtualTableScenario GetLightsaberCombat(String jedi, boolean effectOnTable, int[] dark, int[] light) {
        var scn = GetScenario();
        var hallway = scn.GetLSCard("hallway");
        scn.StartGame();
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.DS, VirtualTableScenario._cardLibrary, "13_73");
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.DS, true, false, false);
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToDSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.MoveCardsToLocation(hallway, scn.GetLSCard(jedi), scn.GetDSCard("maul"));
        if (effectOnTable)
            scn.AttachCardsTo(hallway, scn.GetDSCard("card"));
        else
            scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareDSDestiny(dark[1]);
        scn.PrepareDSDestiny(dark[0]);
        scn.PrepareLSDestiny(light[1]);
        scn.PrepareLSDestiny(light[0]);
        scn.DSUseCardAction(objective, "Initiate lightsaber combat");
        scn.DSChooseCard(scn.GetDSCard("maul"));
        scn.DSChooseCard(scn.GetLSCard(jedi));
        return scn;
    }

    /** Maul has just defeated the Jedi and you may respond. */
    private VirtualTableScenario GetQuiGonDefeated(String jedi) {
        var scn = GetLightsaberCombat(jedi, false, new int[] {3, 4}, new int[] {2, 1});
        while (!scn.GetCurrentDecision().getText().contains("RESULT_DETERMINED"))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPass();
        return scn;
    }

    @Test
    public void QuiGonsEndDeploysOnSiteWhereMaulJustDefeatedQuiGonAndPlacesQuiGonOutOfPlay() {
        var scn = GetQuiGonDefeated("quigon");
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard("hallway"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("hallway"), scn.GetDSCard("card")));
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("quigon"));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void QuiGonsEndMayNotDeployWhenMaulDefeatedAnotherJedi() {
        var scn = GetQuiGonDefeated("obi");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void QuiGonsEndMayNotDeployWhenQuiGonDefeatedMaul() {
        var scn = GetLightsaberCombat("quigon", false, new int[] {1, 2}, new int[] {4, 3});
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertInHand(scn.GetDSCard("card"));
        scn.DSExpectDecision("Choose Force to lose");
    }

    /** Obi-Wan's lightsaber combat total after drawing 2 and 1. */
    private float GetObiWansTotal(boolean effectOnTable) {
        var scn = GetLightsaberCombat("obi", effectOnTable, new int[] {3, 4}, new int[] {2, 1});
        if (!effectOnTable)
            scn.MoveCardsToTopOfOwnLostPile(scn.GetDSCard("card"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.gameState().getLightsaberCombatState().getFinalLightsaberCombatTotal(scn.LS);
    }

    @Test
    public void QuiGonsEndAddsTwoToObiWansLightsaberCombatTotalAtSameSite() {
        assertEquals(2 + 1, GetObiWansTotal(false), VirtualTableScenario.epsilon);
        assertEquals(2 + 1 + 2, GetObiWansTotal(true), VirtualTableScenario.epsilon);
    }

    @Test
    public void QuiGonsEndDoesNotAddToAnotherJedisLightsaberCombatTotal() {
        var scn = GetLightsaberCombat("quigon", true, new int[] {3, 4}, new int[] {2, 1});
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(2 + 1, scn.gameState().getLightsaberCombatState().getFinalLightsaberCombatTotal(scn.LS), scn.epsilon);
    }

    /** The Effect is at the hallway with the given character there, and it is the draw phase of the given player's turn. */
    private VirtualTableScenario GetDrawPhase(String character, boolean yourTurn) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hallway"));
        scn.AttachCardsTo(scn.GetLSCard("hallway"), scn.GetDSCard("card"));
        if (yourTurn) {
            scn.MoveCardsToLocation(scn.GetLSCard("hallway"), scn.GetLSCard(character));
            scn.SkipToPhase(Phase.DRAW);
        }
        else {
            scn.SkipToLSTurn();
            scn.MoveCardsToLocation(scn.GetLSCard("hallway"), scn.GetLSCard(character));
            scn.SkipToPhase(Phase.DRAW);
        }
        scn.PassDrawActions();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void QuiGonsEndMakesOpponentLoseOneForceAtEndOfYourTurnWhileObiWanIsAtThatSite() {
        var scn = GetDrawPhase("obi", true);
        scn.LSPayForceLossFromReserveDeck();
        assertEquals(1, scn.GetLSLostPileCount());
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void QuiGonsEndMakesNobodyLoseForceAtEndOfOpponentsTurnOrWithoutObiWan() {
        assertTrue(GetDrawPhase("obi", false).AwaitingDSActivatePhaseActions());
        assertTrue(GetDrawPhase("luke", true).AwaitingLSActivatePhaseActions());
    }

    @Test
    public void QuiGonsEndIsImmuneToControl() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hallway"));
        scn.AttachCardsTo(scn.GetLSCard("hallway"), scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("control"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("control")));
    }
}
