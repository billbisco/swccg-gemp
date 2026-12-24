package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.*;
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

public class Card_210_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("played", "1_72"); // Beru Stew
                    put("played2", "1_72"); // Beru Stew
                    put("other", "12_67"); // Reveal Ourselves To The Jedi
                    put("control", "4_48"); // Control
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("grabber", "210_33");
                    put("spare", "1_194");
                    put("twin", "4_139"); // Control
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void INeverAskThatQuestionStatsAreCorrect() {
        /**
         * Title: I Never Ask That Question
         * Side: Dark
         * Type: Effect
         * Subtype: IMMEDIATE
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Grabber, Episode Vii, Virtual Set 10
         * Set: Virtual Set 10
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("grabber").getBlueprint();

        assertEquals("I Never Ask That Question", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.GRABBER);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    /** Opponent plays an Interrupt in their control phase; you have this much Force. */
    private VirtualTableScenario OpponentPlaysInterrupt(int force) {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("grabber"), scn.GetDSCard("spare"));
        scn.MoveCardsToLSHand(scn.GetLSCard("played"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.LSPlayCard(scn.GetLSCard("played"));
        return scn;
    }

    private VirtualTableScenario Grabbed() {
        var scn = OpponentPlaysInterrupt(2);
        PassUntilGrab(scn);
        scn.DSPlayCard(scn.GetDSCard("grabber"));
        scn.PassAllResponses();
        return scn;
    }

    private void PassUntilGrab(VirtualTableScenario scn) {
        for (int i = 0; i < 6 && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("grabber"), ""); i++) Step(scn);
    }

    @Test
    public void INeverAskThatQuestionUsesTwoForceToDeployOnTableAndStackInterruptJustPlayed() {
        var scn = Grabbed();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("grabber"));
        assertTrue(scn.IsStackedOn(scn.GetDSCard("grabber"), scn.GetLSCard("played")));
        assertEquals(2, scn.GetDSForcePileCount()); //activated by Beru Stew after both were used
    }

    @Test
    public void INeverAskThatQuestionNeedsTwoForce() {
        var scn = OpponentPlaysInterrupt(1);
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("grabber")));
    }

    @Test
    public void INeverAskThatQuestionDoesNotDeployWithoutInterruptJustPlayed() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("grabber"), scn.GetDSCard("spare"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("grabber")));
    }

    private void StackPlayed(VirtualTableScenario scn) {
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("grabber"));
        scn.StackCardsOn(scn.GetDSCard("grabber"), scn.GetLSCard("played"));
    }

    @Test
    public void INeverAskThatQuestionMakesOpponentLoseOneForceWhenPlayingInterruptWithSameTitle() {
        for (String name : new String[]{"played2", "other"}) {
            var scn = Start();
            StackPlayed(scn);
            scn.MoveCardsToDSHand(scn.GetDSCard("spare"));
            scn.MoveCardsToLSHand(scn.GetLSCard(name));
            scn.SkipToLSTurn();
            scn.EnsureLSForcePile(8);
            scn.SkipToPhase(Phase.CONTROL);
            scn.LSPlayCard(scn.GetLSCard(name));
            boolean paid = false;
            for (int i = 0; i < 20 && !scn.AwaitingDSControlPhaseActions(); i++) {
                paid |= scn.AwaitingLSForceLossPayment();
                Step(scn);
            }
            assertEquals(name.equals("played2"), paid);
        }
    }

    private void Battle(VirtualTableScenario scn, String drawer, PhysicalCardImpl drawn) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("ben"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.MoveCardsToTopOfReserveDeck(drawer, drawn);
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment() && !scn.AwaitingDSForceLossPayment() && !scn.AwaitingLSForceLossPayment(); i++) Step(scn);
    }

    @Test
    public void INeverAskThatQuestionMakesOpponentLoseOneForceWhenDrawingSameTitleForDestiny() {
        var scn = Start();
        StackPlayed(scn);
        Battle(scn, VirtualTableScenario.LS, scn.GetLSCard("played2"));
        assertTrue(scn.AwaitingLSForceLossPayment());
        assertFalse(scn.AwaitingDSForceLossPayment());
        scn.LSPayForceLossFromReserveDeck();
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void INeverAskThatQuestionCostsOpponentNothingForDestinyWithOtherTitle() {
        var scn = Start();
        StackPlayed(scn);
        Battle(scn, VirtualTableScenario.LS, scn.GetLSCard("other"));
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void INeverAskThatQuestionCostsYouNothingWhenYouDrawSameTitleYourself() {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("grabber"));
        scn.StackCardsOn(scn.GetDSCard("grabber"), scn.GetLSCard("control"));
        Battle(scn, VirtualTableScenario.DS, scn.GetDSCard("twin"));
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void INeverAskThatQuestionIsImmuneToControl() {
        var scn = Start();
        StackPlayed(scn);
        scn.MoveCardsToLSHand(scn.GetLSCard("control"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("control")));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
