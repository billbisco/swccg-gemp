package com.gempukku.swccgo.cards.set210.light;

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

public class Card_210_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("grabber", "210_16");
                    put("spare", "1_146");
                    put("twin", "4_48"); // Control
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("played", "1_266"); // Scanning Crew
                    put("played2", "1_266"); // Scanning Crew
                    put("other", "10_38"); // Evader & Monnok
                    put("control", "4_139"); // Control
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ItsTrueAllOfItStatsAreCorrect() {
        /**
         * Title: It's True, All Of It
         * Side: Light
         * Type: Effect
         * Subtype: IMMEDIATE
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Grabber, Episode Vii, Virtual Set 10
         * Set: Virtual Set 10
         * Lore: The heroes of the Rebellion know that where there is life, there is hope.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("grabber").getBlueprint();

        assertEquals("It's True, All Of It", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("The heroes of the Rebellion know that where there is life, there is hope.", card.getLore());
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
        scn.MoveCardsToLSHand(scn.GetLSCard("grabber"), scn.GetLSCard("spare"));
        scn.MoveCardsToDSHand(scn.GetDSCard("played"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.DSPlayCard(scn.GetDSCard("played"));
        return scn;
    }

    private VirtualTableScenario Grabbed() {
        var scn = OpponentPlaysInterrupt(2);
        PassUntilGrab(scn);
        scn.LSPlayCard(scn.GetLSCard("grabber"));
        scn.PassAllResponses();
        return scn;
    }

    private void PassUntilGrab(VirtualTableScenario scn) {
        for (int i = 0; i < 6 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("grabber"), ""); i++) Step(scn);
    }

    @Test
    public void ItsTrueAllOfItUsesTwoForceToDeployOnTableAndStackInterruptJustPlayed() {
        var scn = Grabbed();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("grabber"));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("grabber"), scn.GetDSCard("played")));
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void ItsTrueAllOfItNeedsTwoForce() {
        var scn = OpponentPlaysInterrupt(1);
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("grabber")));
    }

    @Test
    public void ItsTrueAllOfItDoesNotDeployWithoutInterruptJustPlayed() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("grabber"), scn.GetLSCard("spare"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("grabber")));
    }

    private void StackPlayed(VirtualTableScenario scn) {
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("grabber"));
        scn.StackCardsOn(scn.GetLSCard("grabber"), scn.GetDSCard("played"));
    }

    @Test
    public void ItsTrueAllOfItMakesOpponentLoseOneForceWhenPlayingInterruptWithSameTitle() {
        for (String name : new String[]{"played2", "other"}) {
            var scn = Start();
            StackPlayed(scn);
            scn.MoveCardsToLSHand(scn.GetLSCard("spare"));
            scn.MoveCardsToDSHand(scn.GetDSCard(name));
            scn.SkipToDSTurn();
            scn.EnsureDSForcePile(6);
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSPlayCard(scn.GetDSCard(name));
            boolean paid = false;
            for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) {
                paid |= scn.AwaitingDSForceLossPayment();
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
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment() && !scn.AwaitingLSForceLossPayment() && !scn.AwaitingDSForceLossPayment(); i++) Step(scn);
    }

    @Test
    public void ItsTrueAllOfItMakesOpponentLoseOneForceWhenDrawingSameTitleForDestiny() {
        var scn = Start();
        StackPlayed(scn);
        Battle(scn, VirtualTableScenario.DS, scn.GetDSCard("played2"));
        assertTrue(scn.AwaitingDSForceLossPayment());
        assertFalse(scn.AwaitingLSForceLossPayment());
        scn.DSPayForceLossFromReserveDeck();
        assertFalse(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void ItsTrueAllOfItCostsOpponentNothingForDestinyWithOtherTitle() {
        var scn = Start();
        StackPlayed(scn);
        Battle(scn, VirtualTableScenario.DS, scn.GetDSCard("other"));
        assertFalse(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void ItsTrueAllOfItCostsYouNothingWhenYouDrawSameTitleYourself() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("grabber"));
        scn.StackCardsOn(scn.GetLSCard("grabber"), scn.GetDSCard("control"));
        Battle(scn, VirtualTableScenario.LS, scn.GetLSCard("twin"));
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertFalse(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void ItsTrueAllOfItIsImmuneToControl() {
        var scn = Start();
        StackPlayed(scn);
        scn.MoveCardsToDSHand(scn.GetDSCard("control"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("control")));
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
