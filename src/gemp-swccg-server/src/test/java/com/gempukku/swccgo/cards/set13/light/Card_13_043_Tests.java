package com.gempukku.swccgo.cards.set13.light;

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

public class Card_13_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blocked", "13_43");
                    put("obi", "13_33");
                    put("quiGon", "11_10");
                }},
                new HashMap<>() {{
                    put("darkStrike", "5_135");
                    put("vader", "1_168");
                    put("vaderSaber", "1_324");
                    put("beaten", "5_163");
                    put("maulStrikes", "12_153");
                    put("maul", "11_54");
                    put("hatred", "13_65");
                    put("hallway", "14_112");
                }},
                30,
                30,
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
    public void StrikeBlockedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("blocked").getBlueprint();

        assertEquals("Strike Blocked", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void StrikeBlockedTakesTopCardOfForcePileIntoHand() {
        var scn = GetScenario();
        var blocked = scn.GetLSCard("blocked");

        scn.StartGame();
        scn.MoveCardsToLSHand(blocked);
        scn.SkipToLSTurn(Phase.CONTROL);
        var top = scn.GetTopOfLSForcePile();
        scn.LSPlayCard(blocked);
        scn.PassAllResponses();
        assertInHand(top);
        assertTrue(scn.GetLSUsedPile().contains(blocked));
    }

    @Test
    public void StrikeBlockedCancelsYouAreBeaten() {
        var scn = GetScenario();
        var blocked = scn.GetLSCard("blocked");
        var quiGon = scn.GetLSCard("quiGon");
        var vader = scn.GetDSCard("vader");
        var vaderSaber = scn.GetDSCard("vaderSaber");
        var beaten = scn.GetDSCard("beaten");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, vader, quiGon);
        scn.AttachCardsTo(vader, vaderSaber);
        scn.MoveCardsToDSHand(beaten);
        scn.MoveCardsToLSHand(blocked);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(beaten, "Prevent");
        scn.DSChooseCard(quiGon);
        scn.PassForceUseResponses();
        scn.LSPlayCard(blocked, "Cancel");
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(blocked));
        assertInZone(Zone.TOP_OF_LOST_PILE, beaten);
        assertFalse(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), quiGon));
    }

    @Test
    public void StrikeBlockedCancelsDarkStrike() {
        var scn = GetScenario();
        var blocked = scn.GetLSCard("blocked");
        var quiGon = scn.GetLSCard("quiGon");
        var darkStrike = scn.GetDSCard("darkStrike");
        var vader = scn.GetDSCard("vader");
        var vaderSaber = scn.GetDSCard("vaderSaber");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, vader, quiGon);
        scn.AttachCardsTo(vader, vaderSaber);
        scn.MoveCardsToDSHand(darkStrike);
        scn.MoveCardsToLSHand(blocked);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(vaderSaber, "Fire");
        scn.DSChooseCard(quiGon);
        scn.LSPass();
        scn.DSPlayCard(darkStrike, "Add 3");
        scn.LSPlayCard(blocked, "Cancel");
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(blocked));
        assertTrue(scn.GetDSLostPile().contains(darkStrike));
    }

    @Test
    public void StrikeBlockedCancelsMaulStrikes() {
        var scn = GetScenario();
        var blocked = scn.GetLSCard("blocked");
        var quiGon = scn.GetLSCard("quiGon");
        var maulStrikes = scn.GetDSCard("maulStrikes");
        var maul = scn.GetDSCard("maul");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, maul, quiGon);
        scn.MoveCardsToDSHand(maulStrikes);
        scn.MoveCardsToLSHand(blocked);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        int destinies = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(maulStrikes, "battle destiny");
        scn.LSPlayCard(blocked, "Cancel");
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(maulStrikes));
        assertEquals(destinies, scn.GetDSBattleDestinyCount());
    }

    private VirtualTableScenario GetCombatCardRevealed() {
        var scn = GetScenario();
        var blocked = scn.GetLSCard("blocked");
        var obi = scn.GetLSCard("obi");
        var maul = scn.GetDSCard("maul");
        var hatred = scn.GetDSCard("hatred");
        var hallway = scn.GetDSCard("hallway");
        var combatCard = scn.GetDSDestiny(7);

        scn.StartGame();
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.DS, VirtualTableScenario._cardLibrary, "13_73");
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.DS, true, false, false);
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToDSSideOfTable(objective, hatred);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.MoveCardsToLocation(hallway, obi, maul);
        scn.StackCardsFaceDownOn(maul, combatCard);
        combatCard.setCombatCard(true);
        scn.MoveCardsToLSHand(blocked);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(4);
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(0);
        scn.DSUseCardAction(objective, "Initiate lightsaber combat");
        scn.DSChooseCard(maul);
        scn.DSChooseCard(obi);
        scn.PassResponses("LIGHTSABER_COMBAT_INITIATED");
        scn.PassResponses("LIGHTSABER_COMBAT_ADD_MODIFY_LIGHTSABER_COMBAT_DESTINIES_STEP");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.LSPass();
        scn.DSUseCardAction(hatred, "Use combat card");
        scn.DSChooseCard(combatCard);
        scn.PassResponses("REMOVED_FROM_STACKED");
        return scn;
    }

    @Test
    public void StrikeBlockedCancelsCombatCardAndOpponentDrawsDestinyReducedByOneInstead() {
        var scn = GetCombatCardRevealed();
        var blocked = scn.GetLSCard("blocked");
        scn.LSPlayCard(blocked, "combat card");
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(4 - 1 + 3, scn.gameState().getLightsaberCombatState().getTotalLightsaberCombatDestinyFromDraws(scn.DS), scn.epsilon);
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSDestiny(7)));
        assertTrue(scn.GetLSUsedPile().contains(blocked));
    }

    @Test
    public void StrikeBlockedMayBeDeclinedSoThatCombatCardIsUsed() {
        var scn = GetCombatCardRevealed();
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(7 + 4, scn.gameState().getLightsaberCombatState().getTotalLightsaberCombatDestinyFromDraws(scn.DS), scn.epsilon);
    }
}
