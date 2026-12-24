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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("barrier", "1_105"); // Rebel Barrier
                    put("barrier2", "1_105"); // Rebel Barrier
                    put("stew", "1_72"); // Beru Stew
                    put("stew2", "1_72"); // Beru Stew
                }},
                new HashMap<>() {{
                    put("tentacle", "221_39");
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TentacleStatsAreCorrect() {
        /**
         * Title: Tentacle
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Effect, A New Hope, Grabber, Virtual Set 21
         * Set: Virtual Set 21
         * Lore: Dianogas use their seven tentacles for both locomotion and catching food. The few survivors of such attacks claim that a dianoga tentacle has the strength of a hydro-clamp.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("tentacle").getBlueprint();

        assertEquals("Tentacle", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Dianogas use their seven tentacles for both locomotion and catching food. The few survivors of such attacks claim that a dianoga tentacle has the strength of a hydro-clamp.", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.A_NEW_HOPE);
            add(Icon.GRABBER);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("tentacle"));
        return scn;
    }

    @Test
    public void TentacleDeploysOnTable() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("tentacle"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("tentacle"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("tentacle"));
    }

    private Zone BarrierPlayed(boolean tentacle) {
        var scn = Start();
        if (tentacle) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("tentacle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("barrier"));
        scn.MoveCardsToDSHand(scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(2);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("storm"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("barrier"), "");
        scn.LSPlayCard(scn.GetLSCard("barrier"));
        Settle(scn);
        return scn.GetLSCard("barrier").getZone();
    }

    @Test
    public void TentacleMakesRebelBarrierLostInterrupt() {
        assertEquals(Zone.TOP_OF_LOST_PILE, BarrierPlayed(true));
        assertEquals(Zone.TOP_OF_USED_PILE, BarrierPlayed(false));
    }

    private void Play(VirtualTableScenario scn, PhysicalCardImpl card) {
        scn.MoveCardsToLSHand(card);
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.LSPlayCard(card);
    }

    @Test
    public void TentacleStacksOneInterruptJustPlayedAndThenEveryNewOneOfSameName() {
        //test1: you may stack it; test2: the next one of that name is stacked first; test3: it still takes effect
        var scn = Table();
        Play(scn, scn.GetLSCard("stew"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("tentacle"), "Grab");
        scn.DSUseCardAction(scn.GetDSCard("tentacle"), "Grab");
        Settle(scn);
        assertTrue(scn.IsStackedOn(scn.GetDSCard("tentacle"), scn.GetLSCard("stew"))); //test1
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        scn.MoveCardsToLSHand(scn.GetLSCard("stew2"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("stew2"));
        Settle(scn);
        assertTrue(scn.IsStackedOn(scn.GetDSCard("tentacle"), scn.GetLSCard("stew2"))); //test2
        assertTrue(scn.GetLSForcePileCount() >= force + 2); //test3
    }

    @Test
    public void TentacleMayDeclineToStackInterrupt() {
        var scn = Table();
        Play(scn, scn.GetLSCard("stew"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("tentacle"), "Grab");
        Settle(scn);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("stew"));
        assertEquals(0, scn.GetStackedCards(scn.GetDSCard("tentacle")).size());
    }

    @Test
    public void TentacleDoesNotStackInterruptOfAnotherNameOnceCardStackedHere() {
        var scn = Table();
        scn.StackCardsOn(scn.GetDSCard("tentacle"), scn.GetLSCard("barrier"));
        Play(scn, scn.GetLSCard("stew"));
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("tentacle"), "Grab", () -> scn.GetLSCard("stew").getZone() == Zone.TOP_OF_LOST_PILE));
    }

    @Test
    public void TentacleShufflesAnyDeckOrPileOncePerGame() {
        //test1: any deck or pile of either player; test2: once per game
        var scn = Table();
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("stew"), scn.GetLSCard("stew2"), scn.GetLSCard("barrier"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("tentacle"), "Shuffle");
        for (var pile : List.of(scn.GetTopOfDSReserveDeck(), scn.GetTopOfDSForcePile(), scn.GetTopOfLSReserveDeck())) assertTrue(mayChoose(scn, VirtualTableScenario.DS, pile)); //test1
        scn.DSChooseCard(scn.GetLSCard("barrier"));
        Settle(scn);
        assertTrue(scn.gameState().getLastMessages().stream().anyMatch(m -> m.contains("huffle") && m.contains("Lost Pile")));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("tentacle"), "Shuffle")); //test2
    }

    @Test
    public void TentacleIsImmuneToAlter() {
        var scn = Table();
        assertTrue(ImmuneTo(scn, scn.GetDSCard("tentacle"), Title.Alter));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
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
