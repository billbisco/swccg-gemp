package com.gempukku.swccgo.cards.set221.light;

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

public class Card_221_064_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hook", "221_64");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("barrier", "1_249"); // Imperial Barrier
                    put("trick", "1_262"); // Ommni Box
                    put("trick2", "1_262");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GrapplingHookStatsAreCorrect() {
        /**
         * Title: Grappling Hook
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Effect, A New Hope, Grabber, Virtual Set 21
         * Set: Virtual Set 21
         * Lore: Stormtrooper utility belts contain basic tools such as a grappling hook to grab onto protrusions. The hook can also be used to ensnare escaping targets.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("hook").getBlueprint();

        assertEquals("Grappling Hook", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Stormtrooper utility belts contain basic tools such as a grappling hook to grab onto protrusions. The hook can also be used to ensnare escaping targets.", card.getLore());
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
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("hook"));
        return scn;
    }

    @Test
    public void GrapplingHookDeploysOnTable() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("hook"));
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("hook"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("hook"));
    }

    private Zone BarrierPlayed(boolean hook) {
        var scn = Start();
        if (hook) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("hook"));
        scn.MoveCardsToDSHand(scn.GetDSCard("barrier"));
        scn.MoveCardsToLSHand(scn.GetLSCard("trooper"));
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(2);
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("trooper"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("barrier"), "");
        scn.DSPlayCard(scn.GetDSCard("barrier"));
        Settle(scn);
        return scn.GetDSCard("barrier").getZone();
    }

    @Test
    public void GrapplingHookMakesImperialBarrierLostInterrupt() {
        assertEquals(Zone.TOP_OF_LOST_PILE, BarrierPlayed(true));
        assertEquals(Zone.TOP_OF_USED_PILE, BarrierPlayed(false));
    }

    private void Play(VirtualTableScenario scn, PhysicalCardImpl card) {
        scn.MoveCardsToDSHand(card);
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        scn.DSPlayCard(card);
    }

    @Test
    public void GrapplingHookStacksOneInterruptJustPlayedAndThenEveryNewOneOfSameName() {
        //test1: you may stack it; test2: the next one of that name is stacked first; test3: it still takes effect
        var scn = Table();
        Play(scn, scn.GetDSCard("trick"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("hook"), "Grab");
        scn.LSUseCardAction(scn.GetLSCard("hook"), "Grab");
        Settle(scn);
        assertTrue(scn.IsStackedOn(scn.GetLSCard("hook"), scn.GetDSCard("trick"))); //test1
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.MoveCardsToDSHand(scn.GetDSCard("trick2"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("trick2"));
        Settle(scn);
        assertTrue(scn.IsStackedOn(scn.GetLSCard("hook"), scn.GetDSCard("trick2"))); //test2
        assertTrue(scn.gameState().getLastMessages().stream().anyMatch(m -> m.contains("Dark Side Player shuffles"))); //test3
    }

    @Test
    public void GrapplingHookMayDeclineToStackInterrupt() {
        var scn = Table();
        Play(scn, scn.GetDSCard("trick"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("hook"), "Grab");
        Settle(scn);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("trick"));
        assertEquals(0, scn.GetStackedCards(scn.GetLSCard("hook")).size());
    }

    @Test
    public void GrapplingHookDoesNotStackInterruptOfAnotherNameOnceCardStackedHere() {
        var scn = Table();
        scn.StackCardsOn(scn.GetLSCard("hook"), scn.GetDSCard("barrier"));
        Play(scn, scn.GetDSCard("trick"));
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("hook"), "Grab", () -> scn.GetDSCard("trick").getZone() == Zone.TOP_OF_USED_PILE));
    }

    @Test
    public void GrapplingHookShufflesAnyDeckOrPileOncePerGame() {
        //test1: any deck or pile of either player; test2: once per game
        var scn = Table();
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("trick"), scn.GetDSCard("trick2"), scn.GetDSCard("barrier"));
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("hook"), "Shuffle");
        for (var pile : List.of(scn.GetTopOfLSReserveDeck(), scn.GetTopOfLSForcePile(), scn.GetTopOfDSReserveDeck())) assertTrue(mayChoose(scn, VirtualTableScenario.LS, pile)); //test1
        scn.LSChooseCard(scn.GetDSCard("barrier"));
        Settle(scn);
        assertTrue(scn.gameState().getLastMessages().stream().anyMatch(m -> m.contains("huffle") && m.contains("Lost Pile")));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("hook"), "Shuffle")); //test2
    }

    @Test
    public void GrapplingHookIsImmuneToAlter() {
        var scn = Table();
        assertTrue(ImmuneTo(scn, scn.GetLSCard("hook"), Title.Alter));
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
