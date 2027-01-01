package com.gempukku.swccgo.cards.set200.dark;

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

public class Card_200_099_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("looter", "2_49"); // Grimtaash
                    put("theirs", "12_43"); // I Will Not Defer
                    put("other", "12_42"); // Credits Will Do Fine ([Coruscant], not a Political Effect)
                }},
                new HashMap<>() {{
                    put("shield", "200_99");
                    put("effect", "12_138"); // Our Blockade Is Perfectly Legal
                    put("soldier", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void VoteOfNoConfidenceStatsAreCorrect() {
        /**
         * Title: Vote Of No Confidence
         * Side: Dark
         * Type: Defensive Shield
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Defensive Shield, Episode I, Virtual Defensive Shield
         * Set: Virtual Set D
         * Lore: 'He is mired by baseless accusations of corruption.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("Vote Of No Confidence", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals("'He is mired by baseless accusations of corruption.'", card.getLore());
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
        if (shield) scn.MoveCardsToSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToHand(scn.GetLSCard("looter"));
        scn.DrawCardsFromReserve(VirtualTableScenario.DS, cards - scn.GetDSHandCount());
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertEquals(cards, scn.GetDSHandCount());
        scn.LSUseCardAction(scn.GetLSCard("looter"), "Place random cards");
        return scn;
    }

    private int LeftInHand(int cards, boolean shield) {
        var scn = Hand(cards, shield);
        for (int i = 0; i < 40 && !scn.AwaitingDSControlPhaseActions(); i++) {
            if (shield && Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("shield"), "Place card")) scn.DSPass();
            else Step(scn);
        }
        return scn.GetDSHandCount();
    }

    @Test
    public void VoteOfNoConfidenceStopsOpponentRemovingCardsFromYourHandWhileFourteenOrFewer() {
        assertEquals(8, LeftInHand(14, false));
        assertEquals(14, LeftInHand(14, true));
        assertEquals(13, LeftInHand(13, true));
        assertEquals(8, LeftInHand(15, true));
    }

    @Test
    public void VoteOfNoConfidenceMayPlaceCardFromHandInUsedPileIfGrimtaashJustPlayed() {
        //test1: one card from hand in Used Pile; test2: with 14 cards left the others are safe
        var scn = Hand(15, true);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("shield"), "Place card");
        scn.DSUseCardAction(scn.GetDSCard("shield"), "Place card");
        int used = scn.GetDSUsedPileCount();
        Settle(scn);
        assertEquals(used + 1, scn.GetDSUsedPileCount()); //test1
        assertEquals(14, scn.GetDSHandCount()); //test2
    }

    private VirtualTableScenario Politics() {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("shield"), scn.GetDSCard("effect"), scn.GetLSCard("theirs"), scn.GetLSCard("other"));
        return scn;
    }

    @Test
    public void VoteOfNoConfidenceSuspendsCoruscantPoliticalEffectForRemainderOfTurnOncePerTurn() {
        //test1: only a [Coruscant] Political Effect, yours or opponent's; test2: suspended; test3: once per turn; test4: until end of turn
        var scn = Politics();
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("shield"), "Suspend");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("effect"), scn.GetLSCard("theirs"))); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("other")));
        scn.DSChooseCard(scn.GetLSCard("theirs"));
        Settle(scn);
        assertTrue(scn.GetLSCard("theirs").isSuspended()); //test2
        assertFalse(scn.GetDSCard("effect").isSuspended());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("shield"), "Suspend")); //test3
        StepTo(scn, VirtualTableScenario.DS, Phase.DRAW);
        assertTrue(scn.GetLSCard("theirs").isSuspended());
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.GetLSCard("theirs").isSuspended()); //test4
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("shield"), "Suspend"));
    }

    @Test
    public void VoteOfNoConfidenceSuspendsPoliticalEffectAtStartOfOpponentsTurn() {
        var scn = Politics();
        StepTo(scn, VirtualTableScenario.DS, Phase.DRAW);
        while (scn.GetCurrentPlayer().equals(VirtualTableScenario.DS)) Step(scn);
        while (!Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("shield"), "Suspend")) {
            assertFalse(scn.AwaitingLSActivatePhaseActions());
            Step(scn);
        }
        scn.DSUseCardAction(scn.GetDSCard("shield"), "Suspend");
        scn.DSChooseCard(scn.GetLSCard("theirs"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertTrue(scn.GetLSCard("theirs").isSuspended());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("shield"), "Suspend"));
    }

    @Test
    public void VoteOfNoConfidenceIsNotOfferedWithoutCoruscantPoliticalEffect() {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("shield"), scn.GetLSCard("other"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("shield"), "Suspend"));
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
