package com.gempukku.swccgo.cards.set1105.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1105_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "13_33");
                    put("hallway", "14_51");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                    put("vader", "1_168");
                    put("vader2", "5_94");
                    put("epic", "5_129");
                    put("focused", "5_141");
                    put("parry", "11_83");
                    put("feeling", "1105_28");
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
    public void BadFeelingHaveIStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("feeling").getBlueprint();

        assertEquals("Bad Feeling Have I", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BadFeelingHaveIDeploysOnTableAndPreventsLightsaberCombat() {
        var scn = GetScenario();
        var feeling = scn.GetDSCard("feeling");

        scn.StartGame();
        scn.MoveCardsToDSHand(feeling);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(feeling));
        scn.DSDeployCard(feeling);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, feeling);
        assertTrue(scn.game().getModifiersQuerying().hasFlagActive(
                scn.gameState(), ModifierFlag.MAY_NOT_INITIATE_LIGHTSABER_COMBAT, scn.DS));
    }

    @Test
    public void BadFeelingHaveIIsImmuneToAlter() {
        var scn = GetScenario();
        assertTrue(scn.GetDSCard("feeling").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    /** Maul and Obi-Wan are present together and the given player's objective is on the side that allows lightsaber combat. */
    private PhysicalCardImpl combatObjective(VirtualTableScenario scn, String player, String blueprintId) {
        var hallway = scn.GetLSCard("hallway");
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(player, VirtualTableScenario._cardLibrary, blueprintId);
        scn.StartGame();
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLocation(hallway, scn.GetLSCard("obi"), scn.GetDSCard("maul"));
        scn.gameState().addCardToZone(objective, Zone.HAND, player, true, false, false);
        scn.MoveCardsToSideOfTable(player, objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        return objective;
    }

    @Test
    public void BadFeelingHaveIYouMayInitiateLightsaberCombatWithoutIt() {
        var scn = GetScenario();
        var objective = combatObjective(scn, scn.DS, "13_73");
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(scn.DSCardActionAvailable(objective, "Initiate lightsaber combat"));
    }

    @Test
    public void BadFeelingHaveIYouMayNotInitiateLightsaberCombat() {
        var scn = GetScenario();
        var objective = combatObjective(scn, scn.DS, "13_73");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("feeling"));
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(objective, "Initiate lightsaber combat"));
    }

    @Test
    public void BadFeelingHaveIOpponentMayStillInitiateLightsaberCombat() {
        var scn = GetScenario();
        var objective = combatObjective(scn, scn.LS, "13_46");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("feeling"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSCardActionAvailable(objective, "Initiate lightsaber combat"));
    }

    @Test
    public void BadFeelingHaveIDeploysVaderFromReserveDeckForTwoExtraForceOncePerGame() {
        var scn = GetScenario();
        var feeling = scn.GetDSCard("feeling");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(feeling);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(8);
        scn.DrainDSForcePileTo(8);
        scn.MoveCardsToTopOfDSReserveDeck(vader);
        scn.DSUseCardAction(feeling, "Deploy Vader");
        scn.DSChooseCard(vader);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), vader);
        assertEquals(0, scn.GetDSForcePileCount());

        scn.MoveOutOfPlay(vader);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(9);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("vader2"));
        assertFalse(scn.DSCardActionAvailable(feeling, "Deploy Vader"));
    }

    @Test
    public void BadFeelingHaveICannotDeployVaderWithOneForceTooFew() {
        var scn = GetScenario();
        var feeling = scn.GetDSCard("feeling");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(feeling);
        scn.MoveOutOfPlay(scn.GetDSCard("vader2"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(7);
        scn.DrainDSForcePileTo(7);
        scn.MoveCardsToTopOfDSReserveDeck(vader);
        scn.DSUseCardAction(feeling, "Deploy Vader");
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, vader));
    }

    @Test
    public void BadFeelingHaveITakesADuelCardWithoutAbilityIntoHandForTwoForceAsOftenAsYouLike() {
        var scn = GetScenario();
        var feeling = scn.GetDSCard("feeling");
        var epic = scn.GetDSCard("epic");
        var focused = scn.GetDSCard("focused");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(feeling);
        scn.MoveCardsToBottomOfDSReserveDeck(epic, focused, scn.GetDSCard("maul"), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.DrainDSForcePileTo(4);
        scn.DSUseCardAction(feeling, "Take a duel card");
        scn.PassAllResponsesUntil("Choose card");
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.DS, epic));
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.DS, focused));
        // Darth Maul has "duel" in his game text but he has ability; Darth Vader has no "duel"
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("maul")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("vader")));
        scn.DSChooseCard(epic);
        scn.PassAllResponses();
        assertInHand(epic);
        assertEquals(2, scn.GetDSForcePileCount());

        scn.LSPass();
        scn.DSUseCardAction(feeling, "Take a duel card");
        scn.PassAllResponsesUntil("Choose card");
        scn.DSChooseCard(focused);
        scn.PassAllResponses();
        assertInHand(focused);
        assertEquals(0, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(feeling, "Take a duel card"));
    }
}
