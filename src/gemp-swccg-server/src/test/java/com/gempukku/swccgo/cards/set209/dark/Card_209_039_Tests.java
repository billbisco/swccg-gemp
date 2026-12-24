package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_209_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("ben", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("card", "209_39");
                    put("kylo", "204_43"); // Kylo Ren
                    put("fo", "204_40"); // First Order Stormtrooper
                    put("fo2", "204_40"); // First Order Stormtrooper
                    put("storm", "1_194"); // Stormtrooper (no First Order character)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SupremeLeaderSnokeStatsAreCorrect() {
        /**
         * Title: Supreme Leader Snoke
         * Side: Dark
         * Type: Dark Jedi Master, First Order
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 5
         * Power: 3
         * Ability: 7
         * Forfeit: 8
         * Icons: Dark Jedi Master, First Order, Episode VII, Virtual Set 9
         * Keywords: Leader
         * Persona: Snoke
         * Set: Virtual Set 9
         * Lore: Leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Supreme Leader Snoke", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals("Leader.", card.getLore());
        assertTrue(card.hasPersona(Persona.SNOKE));
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DARK_JEDI_MASTER);
            add(CardType.FIRST_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_JEDI_MASTER);
            add(Icon.FIRST_ORDER);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private int LostToBattle(String initiator, String... fighters) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        for (String fighter : fighters) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(fighter));
        if (initiator.equals(VirtualTableScenario.LS)) scn.SkipToLSTurn(Phase.BATTLE);
        else scn.SkipToPhase(Phase.BATTLE);
        int before = scn.GetLSLostPileCount();
        int own = scn.GetDSLostPileCount();
        scn.InitiateBattle(initiator, scn.GetDSStartingLocation());
        for (int i = 0; i < 40 && !scn.DecisionAvailable(initiator, "weapons segment action"); i++) Step(scn);
        assertEquals(own, scn.GetDSLostPileCount());
        return scn.GetLSLostPileCount() - before;
    }

    @Test
    public void SupremeLeaderSnokeMakesOpponentLoseOneForceIfYouInitiatedBattleWithAllAbilityFromFirstOrder() {
        //test1: First Order characters only; test2: not with an Imperial's ability; test3: not if the opponent initiated
        assertEquals(1, LostToBattle(VirtualTableScenario.DS, "fo", "fo2")); //test1
        assertEquals(0, LostToBattle(VirtualTableScenario.DS, "fo", "storm")); //test2
        assertEquals(0, LostToBattle(VirtualTableScenario.LS, "fo", "fo2")); //test3
    }

    @Test
    public void SupremeLeaderSnokeJustLostMakesKyloPowerPlusThreeUntilEndOfYourNextTurn() {
        //test1: Kylo and nobody else; test2: still in the opponent's turn and in your next turn; test3: over after it
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("ben"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("kylo"), scn.GetDSCard("fo"));
        scn.SkipToPhase(Phase.BATTLE);
        assertEquals(5, scn.GetPower(scn.GetDSCard("kylo")));
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 100 && !DSMayChoose(scn, "card"); i++) Step(scn);
        scn.DSChooseCard(scn.GetDSCard("card"));
        for (int i = 0; i < 100 && scn.IsActiveBattle(); i++) Step(scn);
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("card")));
        assertEquals(5 + 3, scn.GetPower(scn.GetDSCard("kylo"))); //test1
        assertEquals(2, scn.GetPower(scn.GetDSCard("fo")));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertEquals(5 + 3, scn.GetPower(scn.GetDSCard("kylo"))); //test2
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertEquals(5 + 3, scn.GetPower(scn.GetDSCard("kylo")));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertEquals(5, scn.GetPower(scn.GetDSCard("kylo"))); //test3
    }

    @Test
    public void SupremeLeaderSnokeIsImmuneToAttritionLessThanEightOrLessThanFourWithKylo() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("fo"));
        assertEquals(8, Immunity(scn, scn.GetDSCard("card")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("kylo"));
        assertEquals(8, Immunity(scn, scn.GetDSCard("card")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("kylo"));
        assertEquals(4, Immunity(scn, scn.GetDSCard("card")), scn.epsilon);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
