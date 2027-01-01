package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_201_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "13_9"); // Chewie, Enraged ([Maintenance])
                    put("obiwan", "1_21");
                    put("commission", "2_54"); // Out Of Commission
                    put("sense", "1_109");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("turnoff", "201_37");
                    put("knowledge", "200_110"); // Knowledge And Defense (Starting Effect)
                    put("order", "13_54"); // Battle Order (Defensive Shield)
                    put("storm", "1_194");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TurnItOffTurnItOffStatsAreCorrect() {
        /**
         * Title: Turn It Off! Turn It Off!
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Interrupt, Hoth, Virtual Set 1
         * Set: Virtual Set 1
         * Lore: 'Turn it off! Turn it off! Off! TURN IT OFF!'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("turnoff").getBlueprint();

        assertEquals("Turn It Off! Turn It Off!", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("'Turn it off! Turn it off! Off! TURN IT OFF!'", card.getLore());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Shields(boolean shield) {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("knowledge"));
        if (shield) scn.StackCardsFaceDownOn(scn.GetDSCard("knowledge"), scn.GetDSCard("order"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToHand(scn.GetDSCard("turnoff"), scn.GetLSCard("sense"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void TurnItOffPlaysDefensiveShieldFromUnderStartingEffectImmuneToSense() {
        //test1: Sense may not cancel it; test2: the shield is on table; test3: Used Interrupt
        var scn = Shields(true);
        scn.DSPlayCard(scn.GetDSCard("turnoff"), "Defensive Shield");
        scn.DSChooseCard(scn.GetDSCard("order"));
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("sense"), "", scn::AwaitingLSControlPhaseActions)); //test1
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("order")); //test2
        assertInZone(Zone.USED_PILE, scn.GetDSCard("turnoff")); //test3
    }

    @Test
    public void TurnItOffNeedsDefensiveShieldUnderYourStartingEffect() {
        var scn = Shields(false);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("turnoff")));
    }

    private VirtualTableScenario OpponentDeploys(String card) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"), scn.GetDSCard("vader"));
        scn.MoveCardsToHand(scn.GetDSCard("turnoff"), scn.GetLSCard(card), scn.GetLSCard("sense"));
        LSReady(scn, 10);
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void TurnItOffPreventsJustDeployedMaintenanceCardFromBattlingForRemainderOfTurn() {
        //test1: Sense may not cancel it; test2: no battle this turn; test3: next turn it may
        var scn = OpponentDeploys("chewie");
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("turnoff"), "battling");
        scn.DSPlayCard(scn.GetDSCard("turnoff"), "battling");
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("sense"), "", scn::AwaitingDSDeployPhaseActions)); //test1
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCanInitiateBattle(scn.GetDSStartingLocation())); //test2
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
        scn.LSPass();
        scn.DSPass();
        for (int i = 0; i < 30 && scn.GetCurrentPlayer().equals(VirtualTableScenario.LS); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("chewie"), "Use 2 Force")) scn.LSUseCardAction(scn.GetLSCard("chewie"), "Use 2 Force");
            else Step(scn);
        }
        StepTo(scn, VirtualTableScenario.DS, Phase.BATTLE);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chewie"));
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("chewie"))); //test3
    }

    @Test
    public void TurnItOffDoesNotAffectCardWithoutMaintenanceIcon() {
        var scn = OpponentDeploys("obiwan");
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("turnoff"), "", scn::AwaitingDSDeployPhaseActions));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(scn.GetDSStartingLocation()));
    }

    @Test
    public void TurnItOffCancelsOutOfCommissionAttemptingToPlaceCardOutOfPlay() {
        var scn = Start();
        scn.MoveCardsToHand(scn.GetDSCard("turnoff"), scn.GetLSCard("commission"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("commission"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("turnoff"), "Cancel");
        scn.DSPlayCard(scn.GetDSCard("turnoff"), "Cancel");
        Settle(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("commission"), scn.GetDSCard("vader"));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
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
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
