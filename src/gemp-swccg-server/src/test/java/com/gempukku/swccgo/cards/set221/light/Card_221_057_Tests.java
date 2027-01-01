package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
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

public class Card_221_057_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("win", "221_57");
                    put("aggression", "200_35"); // Anger, Fear, Aggression (Starting Effect)
                    put("plan", "13_8"); // Battle Plan (Defensive Shield)
                    put("quigon", "11_10");
                    put("junkyard", "12_87"); // Tatooine: Watto's Junkyard
                    put("arena", "11_44"); // Tatooine: Podrace Arena
                    put("race", "11_24"); // Boonta Eve Podrace
                    put("pod", "11_47"); // Anakin's Podracer
                    put("raced", "1_28");
                    put("inhand", "1_11");
                    put("luke", "1_19");
                    put("saber", "1_155");
                }},
                new HashMap<>() {{
                    put("knowledge", "200_110"); // Knowledge And Defense (Starting Effect)
                    put("order", "13_54"); // Battle Order (Defensive Shield)
                    put("maul", "14_77"); // Darth Maul With Lightsaber
                    put("sebulba", "11_97");
                    put("draced", "1_194");
                    put("dinhand", "1_302");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void EitherWayYouWinStatsAreCorrect() {
        /**
         * Title: Either Way, You Win
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Tatooine, Episode I, Virtual Set 21
         * Set: Virtual Set 21
         * Lore: "Deal!"
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("win").getBlueprint();

        assertEquals("Either Way, You Win", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("\"Deal!\"", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario WithStartingEffects() {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("aggression"), scn.GetDSCard("knowledge"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("aggression"), scn.GetLSCard("plan"));
        scn.StackCardsFaceDownOn(scn.GetDSCard("knowledge"), scn.GetDSCard("order"));
        scn.MoveCardsToLSHand(scn.GetLSCard("win"), scn.GetLSCard("inhand"));
        scn.MoveCardsToDSHand(scn.GetDSCard("dinhand"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void EitherWayYouWinEachPlayerMayPlayDefensiveShieldFromUnderStartingEffect() {
        var scn = WithStartingEffects();
        scn.LSPlayCard(scn.GetLSCard("win"));
        scn.PassAllResponses();
        scn.LSChoose("Play a Defensive Shield from under Starting Effect");
        scn.DSChoose("Play a Defensive Shield from under Starting Effect");
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("plan"), scn.GetDSCard("order"));
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetLSCard("win").getZone());
    }

    @Test
    public void EitherWayYouWinEachPlayerMayChooseToDoNothing() {
        var scn = WithStartingEffects();
        scn.LSPlayCard(scn.GetLSCard("win"));
        scn.PassAllResponses();
        scn.LSChoose("Do nothing");
        scn.PassAllResponses();
        scn.DSChoose("Do nothing");
        scn.PassAllResponses();
        assertEquals(1, scn.GetStackedCards(scn.GetLSCard("aggression")).size());
        assertEquals(1, scn.GetStackedCards(scn.GetDSCard("knowledge")).size());
        assertInHand(scn.GetLSCard("inhand"), scn.GetDSCard("dinhand"));
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    @Test
    public void EitherWayYouWinEachPlayerMayExchangeCardInHandWithTheirRaceDestiny() {
        //test1: Light Side exchanges its own race destiny; test2: Dark Side its own; test3: the new cards are race destinies
        var scn = WithStartingEffects();
        scn.MoveLocationToTable(scn.GetLSCard("arena"));
        scn.AttachCardsTo(scn.GetLSCard("arena"), scn.GetLSCard("race"), scn.GetLSCard("pod"), scn.GetDSCard("sebulba"));
        scn.StackCardsOn(scn.GetLSCard("pod"), scn.GetLSCard("raced"));
        scn.GetLSCard("raced").setRaceDestinyForPlayer(VirtualTableScenario.LS);
        scn.StackCardsOn(scn.GetDSCard("sebulba"), scn.GetDSCard("draced"));
        scn.GetDSCard("draced").setRaceDestinyForPlayer(VirtualTableScenario.DS);
        scn.LSPlayCard(scn.GetLSCard("win"));
        scn.PassAllResponses();
        scn.LSChoose("Exchange a card in hand with one of your race destinies");
        scn.DSChoose("Exchange a card in hand with one of your race destinies");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("raced")); //test1
        assertTrue(scn.IsStackedOn(scn.GetLSCard("pod"), scn.GetLSCard("inhand")));
        assertInHand(scn.GetDSCard("draced")); //test2
        assertTrue(scn.IsStackedOn(scn.GetDSCard("sebulba"), scn.GetDSCard("dinhand")));
        assertEquals(VirtualTableScenario.LS, scn.GetLSCard("inhand").getRaceDestinyForPlayer()); //test3
        assertEquals(VirtualTableScenario.DS, scn.GetDSCard("dinhand").getRaceDestinyForPlayer());
    }

    private VirtualTableScenario BattleWithQuiGon(PhysicalCardImpl site, VirtualTableScenario scn, String hero) {
        scn.MoveCardsToLocation(site, scn.GetLSCard(hero), scn.GetLSCard("luke"), scn.GetDSCard("maul"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("win"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassResponses("Force - Optional");
        return scn;
    }

    @Test
    public void EitherWayYouWinStopsWeaponsFromFiringInBattleWithQuiGonAtJunkyard() {
        //test1: no weapon, no permanent weapon may fire; test2: without the Interrupt they may
        for (boolean play : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetLSCard("junkyard"));
            BattleWithQuiGon(scn.GetLSCard("junkyard"), scn, "quigon");
            assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("win"), "Prevent"));
            if (play) scn.LSPlayCard(scn.GetLSCard("win"), "Prevent");
            scn.PassAllResponses();
            assertTrue(scn.AwaitingLSWeaponsSegmentActions());
            assertEquals(!play, scn.LSCardActionAvailable(scn.GetLSCard("saber"), "Fire"));
            scn.LSPass();
            assertEquals(!play, scn.DSCardActionAvailable(scn.GetDSCard("maul"), "Fire"));
        }
    }

    @Test
    public void EitherWayYouWinMayNotStopWeaponsWithoutQuiGonOrAtAnotherSite() {
        //test1: no Qui-Gon; test2: not a junkyard
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("junkyard"));
        BattleWithQuiGon(scn.GetLSCard("junkyard"), scn, "inhand");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("win"), "Prevent")); //test1
        scn = Start();
        BattleWithQuiGon(scn.GetDSStartingLocation(), scn, "quigon");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("win"), "Prevent")); //test2
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
