package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("momaw", "1_20");
                }},
                new HashMap<>() {{
                    put("tarl", "221_30");
                    put("storm", "1_194");
                    put("storm2", "1_194");
                    put("vader", "1_168");
                    put("agent", "1_163");
                    put("agent2", "1_166");
                    put("isb", "7_299"); // ISB Operations
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SergeantTarlStatsAreCorrect() {
        /**
         * Title: Sergeant Tarl
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 3
         * Icons: Imperial, Warrior, Endor, Virtual Set 21
         * Keywords: Stormtrooper
         * Species: Corellian
         * Set: Virtual Set 21
         * Lore: Took part in the capture of the Rebel Blockade Runner Tantive IV. Stormtrooper trained on Corulag. Corellia native.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("tarl").getBlueprint();

        assertEquals("Sergeant Tarl", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Took part in the capture of the Rebel Blockade Runner Tantive IV. Stormtrooper trained on Corulag. Corellia native.", card.getLore());
        assertEquals(Species.CORELLIAN, card.getSpecies());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.STORMTROOPER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetDSCard("isb"));
        scn.StartGame();
        return scn;
    }

    @Test
    public void SergeantTarlIsPowerPlusTwoForRemainderOfTurnWhenDeployed() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("tarl"));
        DSReady(scn, 4);
        scn.DSDeployCard(scn.GetDSCard("tarl"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        Settle(scn);
        assertEquals(2 + 2, scn.GetPower(scn.GetDSCard("tarl")));
        scn.SkipToLSTurn();
        assertEquals(2, scn.GetPower(scn.GetDSCard("tarl")));
    }

    private VirtualTableScenario Battle(String... companions) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tarl"), scn.GetLSCard("luke"), scn.GetLSCard("momaw"));
        for (String companion : companions) {
            if (companion.startsWith("agent") && scn.GetDSCard("isb").getZone() != Zone.SIDE_OF_TABLE) {
                scn.GetDSCard("isb").setObjectiveDeploymentComplete(true);
                scn.MoveCardsToSideOfTable(scn.GetDSCard("isb"));
            }
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), companion.startsWith("trooper") ? scn.GetLSCard(companion) : scn.GetDSCard(companion));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        return scn;
    }

    private boolean MayTarget(String... companions) {
        var scn = Battle(companions);
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("tarl"), "Target", () -> scn.IsReachedPowerSegment() || scn.IsReachedDamageSegment() || !scn.IsActiveBattle());
    }

    @Test
    public void SergeantTarlTargetsOnlyWithTwoOfYourTroopersOrTwoISBAgents() {
        //test1: two of your troopers, two ISB agents; test2: one, or the opponent's troopers
        assertTrue(MayTarget("storm", "storm2")); //test1
        assertTrue(MayTarget("agent", "agent2"));
        assertFalse(MayTarget("storm", "vader")); //test2
        assertFalse(MayTarget("trooper", "trooper2"));
        assertFalse(MayTarget("storm", "trooper"));
    }

    @Test
    public void SergeantTarlMakesTargetedRebelImmuneToAttritionAndCancelsItsGameText() {
        //test1: a Rebel, not an alien; test2: immune to attrition and game text canceled; test3: for this battle
        var scn = Battle("storm", "storm2");
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("tarl"), "Target");
        scn.DSUseCardAction(scn.GetDSCard("tarl"), "Target");
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("momaw"))); //test1
        scn.DSChooseCard(scn.GetLSCard("luke"));
        Settle(scn);
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard("luke"))); //test2
        assertTrue(scn.GetLSCard("luke").isGameTextCanceled());
        assertFalse(scn.GetLSCard("momaw").isGameTextCanceled());
        for (int i = 0; i < 100 && scn.IsActiveBattle(); i++) Step(scn);
        assertFalse(scn.IsImmuneToAttrition(scn.GetLSCard("luke"))); //test3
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

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
