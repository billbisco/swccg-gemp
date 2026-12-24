package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_026_Tests {
    private static final StartingSetup DS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("operations", "7_299"); // ISB Operations (makes characters with ISB in lore ISB agents)
                put("city", "7_277"); // Coruscant: Imperial City
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yavin4", "1_135");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("partagaz", "221_26");
                    put("yularen", "1_166"); // Colonel Wullf Yularen (ISB, leader)
                    put("vandolay", "201_23"); // Corporal Vandolay (ISB, no leader)
                    put("kallus", "203_22"); // Agent Kallus (ISB, leader)
                    put("veers", "3_87"); // General Veers (leader, no ISB)
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("tatooine", "1_289"); // Tatooine
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, DS_START,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MajorPartagazStatsAreCorrect() {
        /**
         * Title: Major Partagaz
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 3
         * Power: 2
         * Ability: 4
         * Forfeit: 5
         * Icons: Imperial, Virtual Set 21
         * Keywords: Leader
         * Set: Virtual Set 21
         * Lore: ISB leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("partagaz").getBlueprint();

        assertEquals("Major Partagaz", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("ISB leader.", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        for (String location : new String[]{"cantina", "eisley", "tatooine"}) scn.MoveLocationToTable(scn.GetDSCard(location));
        return scn;
    }

    private String[] BoostedWhenPartagazIsAt(String site) {
        var scn = Start();
        String[] cards = {"vandolay", "yularen", "kallus", "veers"};
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("vandolay"), scn.GetDSCard("yularen"), scn.GetDSCard("veers"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("kallus"));
        float[] power = new float[4], defense = new float[4];
        for (int i = 0; i < 4; i++) {
            power[i] = scn.GetPower(scn.GetDSCard(cards[i]));
            defense[i] = scn.GetDefense(scn.GetDSCard(cards[i]));
        }
        scn.MoveCardsToLocation(scn.GetDSCard(site), scn.GetDSCard("partagaz"));
        var boosted = new java.util.ArrayList<String>();
        for (int i = 0; i < 4; i++) {
            float more = scn.GetPower(scn.GetDSCard(cards[i])) - power[i];
            assertEquals(more, scn.GetDefense(scn.GetDSCard(cards[i])) - defense[i], scn.epsilon);
            if (more == 1) boosted.add(cards[i]);
            else assertEquals(0, more, scn.epsilon);
        }
        return boosted.toArray(new String[0]);
    }

    @Test
    public void MajorPartagazAddsOneToPowerAndDefenseValueOfISBAgentLeadersAtSameAndRelatedSites() {
        //test1: same site; test2: related site; a related system is not included
        assertEquals("yularen", String.join(",", BoostedWhenPartagazIsAt("cantina"))); //test1
        assertEquals("yularen", String.join(",", BoostedWhenPartagazIsAt("eisley"))); //test2
    }

    @Test
    public void MajorPartagazAddsAtAllLocationsWhilePresentAtACoruscantSite() {
        assertEquals("yularen,kallus", String.join(",", BoostedWhenPartagazIsAt("city")));
    }

    @Test
    public void MajorPartagazAddsToHimself() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("partagaz"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("partagaz")), scn.epsilon);
        assertEquals(5, scn.GetDefense(scn.GetDSCard("partagaz")), scn.epsilon);
    }

    private VirtualTableScenario Deploy() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("partagaz"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("veers"));
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("yavin4"));
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("kallus"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(5);
        scn.DSDeployCard(scn.GetDSCard("partagaz"));
        scn.DSChooseCard(scn.GetDSCard("city"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("partagaz"), "Shuffle");
        return scn;
    }

    @Test
    public void MajorPartagazMayShuffleAnyPlayersPileWhenDeployed() {
        var scn = Deploy();
        scn.DSUseCardAction(scn.GetDSCard("partagaz"), "Shuffle");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetTopOfLSReserveDeck(), scn.GetTopOfDSReserveDeck(), scn.GetTopOfLSLostPile(), scn.GetTopOfDSLostPile(), scn.GetTopOfLSUsedPile(), scn.GetTopOfDSUsedPile()));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetTopOfDSForcePile()));
        scn.DSChooseCard(scn.GetTopOfLSLostPile());
        scn.PassAllResponses();
        assertTrue(scn.gameState().getLastMessages().stream().anyMatch(x -> x.contains("shuffles Light Side Player's Lost Pile")));
    }

    @Test
    public void MajorPartagazMayDeclineToShuffle() {
        var scn = Deploy();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.gameState().getLastMessages().stream().anyMatch(x -> x.contains("Lost Pile")));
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
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
