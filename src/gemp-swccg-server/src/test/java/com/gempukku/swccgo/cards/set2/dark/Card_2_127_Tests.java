package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_127_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shuffle", "1_115");
                    put("second", "1_115");
                }},
                new HashMap<>() {{
                    put("grabber", "2_127");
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
         * Subtype: IMMEDIATE
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Effect, A New Hope, Grabber
         * Set: A New Hope
         * Lore: Dianogas use their seven tentacles for both locomotion and catching food. The few survivors of such attacks claim that a dianoga tentacle has the strength of a hydro-clamp.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("grabber").getBlueprint();

        assertEquals("Tentacle", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Dianogas use their seven tentacles for both locomotion and catching food. The few survivors of such attacks claim that a dianoga tentacle has the strength of a hydro-clamp.", card.getLore());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.A_NEW_HOPE);
            add(Icon.GRABBER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario ShufflePlayed(int force) {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("shuffle"), scn.GetLSCard("second"));
        scn.MoveCardsToDSHand(scn.GetDSCard("grabber"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        if (force > 0) scn.DSActivateForceCheat(force);
        scn.LSPlayCard(scn.GetLSCard("shuffle"));
        return scn;
    }

    @Test
    public void TentacleStacksInterruptJustPlayedForOneForceAndMakesItUnique() {
        //test1: the Effect is on table and cost 1 Force; test2: the Interrupt is stacked on it; test3: a second copy may not be played this turn
        var scn = ShufflePlayed(2);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("grabber"), "'grab'");
        scn.DSUseCardAction(scn.GetDSCard("grabber"), "'grab'");
        Settle(scn);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("grabber")); //test1
        assertEquals(1, scn.GetDSForcePileCount());
        assertTrue(scn.IsStackedOn(scn.GetDSCard("grabber"), scn.GetLSCard("shuffle"))); //test2
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("second"))); //test3
    }

    @Test
    public void TentacleNeedsOneForce() {
        var scn = ShufflePlayed(0);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("grabber"), "'grab'", () -> scn.DecisionAvailable(VirtualTableScenario.LS, "ction or Pass") || scn.DecisionAvailable(VirtualTableScenario.DS, "Control action")));
        assertInHand(scn.GetDSCard("grabber"));
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("second")));
    }

    @Test
    public void TentacleIsImmuneToControl() {
        var scn = Start();
        assertTrue(ImmuneTo(scn, scn.GetDSCard("grabber"), Title.Control));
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
