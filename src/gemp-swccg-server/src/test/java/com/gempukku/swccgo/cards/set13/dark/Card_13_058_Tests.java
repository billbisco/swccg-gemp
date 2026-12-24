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

/** Blow Parried */
public class Card_13_058_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("glancing", "5_49"); // Glancing Blow
                    put("clash", "5_38"); // Clash Of Sabers
                    put("journal", "10_15"); // Obi-Wan's Journal
                    put("luke", "1_19"); // Luke Skywalker
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("obi", "13_33"); // Obi-Wan Kenobi, Jedi Knight
                    put("inner", "13_24"); // Inner Strength
                    put("hallway", "14_51"); // Naboo: Theed Palace Hallway
                    put("redraw", "204_23"); // cancels and redraws a just drawn destiny
                }},
                new HashMap<>() {{
                    put("card", "13_58"); // Blow Parried
                    put("vader", "1_168"); // Darth Vader
                    put("maul", "11_54"); // Darth Maul
                    put("sense", "1_267"); // Sense
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BlowParriedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Blow Parried", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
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
    public void BlowParriedTakesTopCardOfForcePileIntoHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        var top = scn.GetTopOfDSForcePile();
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInHand(top);
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void BlowParriedRequiresCardInForcePile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    private void AssertCanceled(VirtualTableScenario scn, PhysicalCardImpl canceled) {
        scn.PassForceUseResponses();
        scn.DSPlayCard(scn.GetDSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, canceled);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    /** Light's battle phase: Luke with a lightsaber battles Vader. */
    private VirtualTableScenario GetLukeWithLightsaber(Phase phase) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("glancing"), scn.GetLSCard("clash"), scn.GetLSCard("journal"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(phase);
        return scn;
    }

    @Test
    public void BlowParriedCancelsGlancingBlow() {
        var scn = GetLukeWithLightsaber(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.LSPlayCard(scn.GetLSCard("glancing"));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayForceLossFromReserveDeck();
        AssertCanceled(scn, scn.GetLSCard("glancing"));
        assertEquals(6, scn.GetPower(scn.GetDSCard("vader")));
    }

    @Test
    public void BlowParriedCancelsClashOfSabers() {
        var scn = GetLukeWithLightsaber(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("clash"));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        AssertCanceled(scn, scn.GetLSCard("clash"));
    }

    @Test
    public void BlowParriedCancelsObiWansJournalBeingDeployed() {
        var scn = GetLukeWithLightsaber(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("journal"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        AssertCanceled(scn, scn.GetLSCard("journal"));
    }

    @Test
    public void BlowParriedCancelsObiWansJournalOnTable() {
        var scn = GetLukeWithLightsaber(Phase.CONTROL);
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("journal"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("card"), "Cancel");
        scn.DSChooseCard(scn.GetLSCard("journal"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("journal"));
    }

    /** In lightsaber combat that Light initiated, Obi-Wan's player has just revealed a combat card of destiny 7 instead of the first destiny. */
    private VirtualTableScenario GetCombatCardRevealed() {
        var scn = GetScenario();
        var hallway = scn.GetLSCard("hallway");
        var combatCard = scn.GetLSDestiny(7);
        scn.StartGame();
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.LS, VirtualTableScenario._cardLibrary, "13_46");
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.LS, true, false, false);
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLSSideOfTable(objective, scn.GetLSCard("inner"));
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.MoveCardsToLocation(hallway, scn.GetLSCard("obi"), scn.GetDSCard("maul"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("obi"), combatCard);
        combatCard.setCombatCard(true);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(4);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(0);
        scn.LSUseCardAction(objective, "Initiate lightsaber combat");
        scn.LSChooseCard(scn.GetLSCard("obi"));
        scn.LSChooseCard(scn.GetDSCard("maul"));
        scn.PassResponses("LIGHTSABER_COMBAT_INITIATED");
        scn.PassResponses("LIGHTSABER_COMBAT_ADD_MODIFY_LIGHTSABER_COMBAT_DESTINIES_STEP");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("inner"), "Use combat card");
        scn.LSChooseCard(combatCard);
        scn.PassResponses("REMOVED_FROM_STACKED");
        return scn;
    }

    @Test
    public void BlowParriedCancelsCombatCardAndOpponentDrawsDestinyReducedByOneInstead() {
        var scn = GetCombatCardRevealed();
        scn.DSPlayCard(scn.GetDSCard("card"), "combat card");
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(4 - 1 + 3, scn.gameState().getLightsaberCombatState().getTotalLightsaberCombatDestinyFromDraws(scn.LS), scn.epsilon);
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSDestiny(7)));
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("card")));
    }

    @Test
    public void BlowParriedMayBeDeclinedSoThatCombatCardIsUsed() {
        var scn = GetCombatCardRevealed();
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(7 + 4, scn.gameState().getLightsaberCombatState().getTotalLightsaberCombatDestinyFromDraws(scn.LS), scn.epsilon);
    }

    @Test
    public void BlowParriedReducesOnlyThatDestinyNotOneDrawnInResponse() {
        //test1: Sense is played against the response to the reduced destiny; its destiny of 6 is not less than Maul's ability of 6
        var scn = GetCombatCardRevealed();
        var redraw = scn.GetLSCard("redraw");
        var sense = scn.GetDSCard("sense");
        scn.MoveCardsToLSHand(redraw);
        scn.MoveCardsToDSHand(sense);
        scn.PrepareDSDestiny(6);
        scn.DSPlayCard(scn.GetDSCard("card"), "combat card");
        while (!(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(redraw)))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(redraw, "re-draw");
        scn.DSPlayCard(sense);
        scn.DSChooseCard(scn.GetDSCard("maul"));
        while (!scn.GetDSUsedPile().contains(sense) && !scn.GetDSLostPile().contains(sense))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertFalse(scn.GetLSLostPile().contains(redraw)); //test1
        assertTrue(scn.GetLSUsedPile().contains(redraw)); //test1
    }
}
