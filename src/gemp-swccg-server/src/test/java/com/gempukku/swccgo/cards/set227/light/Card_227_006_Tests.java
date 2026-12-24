package com.gempukku.swccgo.cards.set227.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("training", "227_6");
                    put("strike", "8_78"); // Rebel Strike Team
                    put("idea", "209_29"); // They Have No Idea We're Coming
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("momaw", "1_20");
                    put("cantina", "1_128");
                    put("farm", "1_132");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("storm", "1_194");
                    put("storm2", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CommandoTrainingStatsAreCorrect() {
        /**
         * Title: Commando Training
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Endor, Virtual Set 27
         * Set: Virtual Set 27
         * Lore: Han's Rebel strike team on the forest moon of Endor was highly trained in the use of blasters and explosives.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("training").getBlueprint();

        assertEquals("Commando Training", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Han's Rebel strike team on the forest moon of Endor was highly trained in the use of blasters and explosives.", card.getLore());
        assertEquals(ExpansionSet.SET_27, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
            add(Icon.VIRTUAL_SET_27);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetLSCard("strike"));
        scn.MoveOutOfPlay(scn.GetLSCard("idea"));
        scn.StartGame();
        return scn;
    }

    private boolean MayDeploy(String objective) {
        var scn = Start();
        if (objective != null) {
            scn.GetLSCard(objective).setObjectiveDeploymentComplete(true);
            scn.MoveCardsToSideOfTable(scn.GetLSCard(objective));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("training"));
        LSReady(scn, 2);
        return scn.LSDeployAvailable(scn.GetLSCard("training"));
    }

    @Test
    public void CommandoTrainingDeploysOnlyWithRebelStrikeTeamOrTheyHaveNoIdeaWereComingOnTable() {
        assertTrue(MayDeploy("strike"));
        assertTrue(MayDeploy("idea"));
        assertFalse(MayDeploy(null));
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("training"));
        return scn;
    }

    @Test
    public void CommandoTrainingMakesYourPersonalForceGenerationTwo() {
        for (String player : List.of(VirtualTableScenario.LS, VirtualTableScenario.DS)) {
            var plain = Start();
            var scn = Table();
            float without = plain.game().getModifiersQuerying().getTotalForceGeneration(plain.gameState(), player);
            float with = scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), player);
            assertEquals(player.equals(VirtualTableScenario.LS) ? 1 : 0, with - without, scn.epsilon);
        }
    }

    private int CostToBattle(String player, String... characters) {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("storm"));
        for (String character : characters) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(character));
        if (player.equals(VirtualTableScenario.LS)) scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        int force = player.equals(VirtualTableScenario.LS) ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount();
        scn.InitiateBattle(player, scn.GetLSStartingLocation());
        return force - (player.equals(VirtualTableScenario.LS) ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount());
    }

    @Test
    public void CommandoTrainingLetsYouInitiateBattlesForFreeWhereYouHaveTwoRebels() {
        //test1: two Rebels; test2: one Rebel, or a Rebel and an alien; test3: the opponent pays
        assertEquals(0, CostToBattle(VirtualTableScenario.LS, "luke", "trooper")); //test1
        assertEquals(1, CostToBattle(VirtualTableScenario.LS, "luke")); //test2
        assertEquals(1, CostToBattle(VirtualTableScenario.LS, "luke", "momaw"));
        assertEquals(1, CostToBattle(VirtualTableScenario.DS, "luke", "trooper")); //test3
    }

    private int LostAtEndOfTurn(String whose, int battlegrounds) {
        var scn = Table();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveLocationToTable(scn.GetLSCard("farm"));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetLSCard("momaw"));
        if (battlegrounds == 3) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        StepTo(scn, whose, Phase.DRAW);
        int lost = scn.GetDSLostPileCount();
        StepTo(scn, scn.GetOpponent(), Phase.CONTROL);
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void CommandoTrainingMakesOpponentLoseOneForceAtEndOfTheirTurnIfYouOccupyThreeBattlegrounds() {
        //test1: three, one of them contested; test2: two; test3: not at the end of your own turn
        assertEquals(1, LostAtEndOfTurn(VirtualTableScenario.DS, 3)); //test1
        assertEquals(0, LostAtEndOfTurn(VirtualTableScenario.DS, 2)); //test2
        assertEquals(0, LostAtEndOfTurn(VirtualTableScenario.LS, 3)); //test3
    }

    @Test
    public void CommandoTrainingIsImmuneToAlter() {
        var scn = Table();
        assertTrue(ImmuneTo(scn, scn.GetLSCard("training"), Title.Alter));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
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
}
