package com.gempukku.swccgo.cards.set222.dark;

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

public class Card_222_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nightclub", "200_57"); // Coruscant: Night Club
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("sisters", "222_15");
                    put("tarkin", "1_179"); // Grand Moff Tarkin (may add battle destiny with Vader)
                    put("motti", "1_164"); // Admiral Motti
                    put("collaboration", "1_239"); // Dark Collaboration (adds two battle destiny)
                    put("plainsisters", "1_195"); // Tonnika Sisters
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("kiffex", "2_147"); // Kiffex
                    put("tie1", "1_304"); // TIE Fighter
                    put("tie2", "1_304"); // TIE Fighter
                    put("card1", "1_244");
                    put("card2", "1_243");
                    put("card3", "1_241");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TonnikaSistersStatsAreCorrect() {
        /**
         * Title: Tonnika Sisters
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 2
         * Icons: Alien, Warrior, Warrior, Virtual Set 22
         * Keywords: Spy, Thief, Female, Assassin
         * Set: Virtual Set 22
         * Lore: Twins. Thieves. Con artists. Spies. Swindlers. Double agents. Brea and Senni use their natural charm to sway the unwary on the fringe of society.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("sisters").getBlueprint();

        assertEquals("Tonnika Sisters", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals("Twins. Thieves. Con artists. Spies. Swindlers. Double agents. Brea and Senni use their natural charm to sway the unwary on the fringe of society.", card.getLore());
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
            add(Keyword.THIEF);
            add(Keyword.FEMALE);
            add(Keyword.ASSASSIN);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void TonnikaSistersArePowerAndForfeitPlusTwoAtCantinaOrNightClub() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveLocationToTable(scn.GetLSCard("nightclub"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sisters"));
        int power = scn.GetPower(scn.GetDSCard("sisters"));
        assertEquals(2, power);
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("sisters")));
        scn.MoveCardsToLocation(scn.GetLSCard("nightclub"), scn.GetDSCard("sisters"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("sisters")));
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("sisters")));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("sisters"));
        assertEquals(5, scn.GetPower(scn.GetDSCard("sisters"))); //the Cantina adds 1 to power of your aliens
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("sisters")));
    }

    /** A battle in which you draw three battle destiny of these values. */
    private VirtualTableScenario DrawDestiny(int... values) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sisters"), scn.GetDSCard("tarkin"), scn.GetDSCard("motti"), scn.GetLSCard("ben"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("collaboration"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("collaboration"));
        scn.PassAllResponses();
        assertEquals(3, scn.GetDSBattleDestinyCount());
        scn.LSPass();
        scn.DSPass();
        scn.LSPass();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        for (int i = values.length - 1; i >= 0; i--) scn.PrepareDSDestiny(values[i]);
        return scn;
    }

    /** Draws all destinies; doubles each time it is offered (or never) and returns how often it was offered. */
    private int Finish(VirtualTableScenario scn, boolean doubleIt) {
        int offers = 0;
        for (int i = 0; i < 60 && !scn.IsReachedDamageSegment() && !scn.LSDecisionAvailable("battle destiny?"); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("sisters"), "Double")) {
                offers++;
                if (doubleIt) {
                    scn.DSUseCardAction(scn.GetDSCard("sisters"), "Double");
                    continue;
                }
            }
            Step(scn);
        }
        return offers;
    }

    @Test
    public void TonnikaSistersMayDoubleBattleDestinyOfTwoTwicePerBattle() {
        //test1: three draws of 2: doubled twice; test2: a destiny of 3 or 1 may not be doubled
        var scn = DrawDestiny(2, 2, 2);
        assertEquals(2, Finish(scn, true)); //test1
        assertEquals(4 + 4 + 2, scn.GetDSTotalDestiny());
        scn = DrawDestiny(3, 1, 2);
        assertEquals(1, Finish(scn, true)); //test2
        assertEquals(3 + 1 + 4, scn.GetDSTotalDestiny());
    }

    @Test
    public void TonnikaSistersMayLeaveBattleDestinyAsItIs() {
        var scn = DrawDestiny(2, 2, 1);
        assertTrue(Finish(scn, false) >= 2);
        assertEquals(2 + 2 + 1, scn.GetDSTotalDestiny());
    }

    @Test
    public void TonnikaSistersDoNotDoubleOpponentsBattleDestiny() {
        var scn = DrawDestiny(1, 1, 1);
        assertEquals(0, Finish(scn, true));
        scn.PrepareLSDestiny(2);
        scn.LSChooseYes();
        for (int i = 0; i < 20 && !scn.IsReachedDamageSegment(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("sisters"), "Double"));
            Step(scn);
        }
        assertTrue(scn.IsReachedDamageSegment());
    }

    private VirtualTableScenario Hand(int cards) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sisters"));
        var hand = List.of(scn.GetDSCard("card1"), scn.GetDSCard("card2"), scn.GetDSCard("card3"));
        for (int i = 0; i < cards; i++) scn.MoveCardsToDSHand(hand.get(i));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void TonnikaSistersMayDrawTwoCardsWithExactlyTwoInHandTwicePerGame() {
        //test1: two cards; test2: not with one or three; test3: twice per game
        var scn = Hand(2);
        scn.DSUseCardAction(scn.GetDSCard("sisters"), "Draw two cards");
        scn.PassAllResponses();
        assertEquals(4, scn.GetDSHandCount()); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sisters"), "Draw two cards")); //test2
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("card1"), scn.GetDSCard("card2"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("sisters"), "Draw two cards");
        scn.PassAllResponses();
        assertEquals(4, scn.GetDSHandCount());
        scn.MoveCardsToTopOfDSUsedPile((PhysicalCardImpl) scn.GetDSHand().get(0), (PhysicalCardImpl) scn.GetDSHand().get(1));
        scn.SkipToPhase(Phase.BATTLE);
        assertEquals(2, scn.GetDSHandCount());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sisters"), "Draw two cards")); //test3
        scn = Hand(3);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sisters"), "Draw two cards")); //test2
        scn = Hand(1);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sisters"), "Draw two cards"));
    }

    @Test
    public void TonnikaSistersAreImmuneToKiffex() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("kiffex"));
        scn.MoveCardsToLocation(scn.GetDSCard("kiffex"), scn.GetDSCard("tie1"), scn.GetDSCard("tie2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sisters"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("plainsisters"));
        assertTrue(scn.game().getModifiersQuerying().isDoubled(scn.gameState(), scn.GetDSCard("plainsisters")));
        assertFalse(scn.game().getModifiersQuerying().isDoubled(scn.gameState(), scn.GetDSCard("sisters")));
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
