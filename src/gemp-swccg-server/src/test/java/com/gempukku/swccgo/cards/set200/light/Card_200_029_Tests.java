package com.gempukku.swccgo.cards.set200.light;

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

public class Card_200_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "200_29");
                    put("effect", "12_43"); // I Will Not Defer
                    put("soldier", "1_28");
                }},
                new HashMap<>() {{
                    put("looter", "2_135"); // Monnok
                    put("theirs", "12_138"); // Our Blockade Is Perfectly Legal
                    put("other", "1112_29"); // (Political Effect without a [Coruscant] icon)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TheRepublicNoLongerFunctionsStatsAreCorrect() {
        /**
         * Title: The Republic No Longer Functions
         * Side: Light
         * Type: Defensive Shield
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Defensive Shield, Episode I, Virtual Defensive Shield
         * Set: Virtual Set D
         * Lore: The first step in removing a political opponent is to bring their reputation into question.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("The Republic No Longer Functions", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals("The first step in removing a political opponent is to bring their reputation into question.", card.getLore());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Hand(int cards, boolean shield) {
        var scn = Start();
        if (shield) scn.MoveCardsToSideOfTable(scn.GetLSCard("shield"));
        scn.MoveCardsToHand(scn.GetDSCard("looter"));
        scn.DrawCardsFromReserve(VirtualTableScenario.LS, cards - scn.GetLSHandCount());
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertEquals(cards, scn.GetLSHandCount());
        scn.DSUseCardAction(scn.GetDSCard("looter"), "Place random cards");
        return scn;
    }

    private int LeftInHand(int cards, boolean shield) {
        var scn = Hand(cards, shield);
        for (int i = 0; i < 40 && !scn.AwaitingLSControlPhaseActions(); i++) {
            if (shield && Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("shield"), "Place card")) scn.LSPass();
            else Step(scn);
        }
        return scn.GetLSHandCount();
    }

    @Test
    public void TheRepublicNoLongerFunctionsStopsOpponentRemovingCardsFromYourHandWhileFourteenOrFewer() {
        assertEquals(8, LeftInHand(14, false));
        assertEquals(14, LeftInHand(14, true));
        assertEquals(13, LeftInHand(13, true));
        assertEquals(8, LeftInHand(15, true));
    }

    @Test
    public void TheRepublicNoLongerFunctionsMayPlaceCardFromHandInUsedPileIfMonnokJustPlayed() {
        //test1: one card from hand in Used Pile; test2: with 14 cards left the others are safe
        var scn = Hand(15, true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("shield"), "Place card");
        scn.LSUseCardAction(scn.GetLSCard("shield"), "Place card");
        int used = scn.GetLSUsedPileCount();
        Settle(scn);
        assertEquals(used + 1, scn.GetLSUsedPileCount()); //test1
        assertEquals(14, scn.GetLSHandCount()); //test2
    }

    private VirtualTableScenario Politics() {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("shield"), scn.GetLSCard("effect"), scn.GetDSCard("theirs"), scn.GetDSCard("other"));
        return scn;
    }

    @Test
    public void TheRepublicNoLongerFunctionsSuspendsCoruscantPoliticalEffectForRemainderOfTurnOncePerTurn() {
        //test1: only a [Coruscant] Political Effect, yours or opponent's; test2: suspended; test3: once per turn; test4: until end of turn
        var scn = Politics();
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("shield"), "Suspend");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("effect"), scn.GetDSCard("theirs"))); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetDSCard("other")));
        scn.LSChooseCard(scn.GetDSCard("theirs"));
        Settle(scn);
        assertTrue(scn.GetDSCard("theirs").isSuspended()); //test2
        assertFalse(scn.GetLSCard("effect").isSuspended());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("shield"), "Suspend")); //test3
        StepTo(scn, VirtualTableScenario.LS, Phase.DRAW);
        assertTrue(scn.GetDSCard("theirs").isSuspended());
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertFalse(scn.GetDSCard("theirs").isSuspended()); //test4
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("shield"), "Suspend"));
    }

    @Test
    public void TheRepublicNoLongerFunctionsSuspendsPoliticalEffectAtStartOfOpponentsTurn() {
        var scn = Politics();
        StepTo(scn, VirtualTableScenario.LS, Phase.DRAW);
        while (scn.GetCurrentPlayer().equals(VirtualTableScenario.LS)) Step(scn);
        while (!Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("shield"), "Suspend")) {
            assertFalse(scn.AwaitingDSActivatePhaseActions());
            Step(scn);
        }
        scn.LSUseCardAction(scn.GetLSCard("shield"), "Suspend");
        scn.LSChooseCard(scn.GetDSCard("theirs"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertTrue(scn.GetDSCard("theirs").isSuspended());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("shield"), "Suspend"));
    }

    @Test
    public void TheRepublicNoLongerFunctionsIsNotOfferedWithoutCoruscantPoliticalEffect() {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("shield"), scn.GetDSCard("other"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("shield"), "Suspend"));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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
