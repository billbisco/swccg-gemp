package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kanan", "217_38");
                    put("chopper", "208_2");
                    put("ezra", "210_14");
                    put("hera", "204_3");
                    put("sabine", "207_9");
                    put("zeb", "208_13");
                    put("luke", "1_19");
                    put("used", "1_28");
                    put("momaw", "1_20");
                    put("warroom", "1_139"); // Yavin 4: Massassi War Room (no Dark Side icon)
                    put("corridor", "5_82"); // Cloud City: Lower Corridor
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void KananJarrusJediKnightStatsAreCorrect() {
        /**
         * Title: Kanan Jarrus, Jedi Knight
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 5
         * Power: 4
         * Ability: 6
         * Forfeit: 6
         * Icons: Rebel, Warrior, Virtual Set 17
         * Persona: Kanan
         * Set: Virtual Set 17
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("kanan").getBlueprint();

        assertEquals("Kanan Jarrus, Jedi Knight", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.KANAN));
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Deploy(String card, boolean kananOnTable) {
        var scn = Start();
        if (kananOnTable) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("kanan"));
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        LSReady(scn, 8);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("momaw"), scn.GetLSCard("used"));
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void KananJarrusJediKnightDrawsTopCardOfUsedPileWheneverYouDeployPhoenixCrew() {
        for (String name : List.of("chopper", "ezra", "hera", "sabine", "zeb", "kanan")) {
            var scn = Deploy(name, !name.equals("kanan"));
            PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("kanan"), "Used Pile");
            var top = scn.GetTopOfLSUsedPile();
            scn.LSUseCardAction(scn.GetLSCard("kanan"), "Used Pile");
            Settle(scn);
            assertInHand(top);
        }
    }

    @Test
    public void KananJarrusJediKnightDoesNotDrawForAnotherCharacter() {
        var scn = Deploy("luke", true);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("kanan"), "Used Pile", scn::AwaitingDSDeployPhaseActions));
    }

    private VirtualTableScenario DrawPhase(String site, boolean moved) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("warroom"));
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        scn.MoveCardsToLocation(site.equals("battleground") ? scn.GetLSStartingLocation() : scn.GetLSCard("warroom"), scn.GetLSCard("kanan"));
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("momaw"), scn.GetLSCard("used"));
        scn.SkipToLSTurn(Phase.MOVE);
        if (moved) {
            scn.LSMoveCard(scn.GetLSCard("kanan"), scn.GetLSCard("corridor"));
            Settle(scn);
            assertAtLocation(scn.GetLSCard("corridor"), scn.GetLSCard("kanan"));
        }
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("momaw"), scn.GetLSCard("used"));
        return scn;
    }

    @Test
    public void KananJarrusJediKnightPeeksAtUsedPileOnceDuringYourDrawPhaseAtBattleground() {
        //test1: not before the draw phase; test2: once; test3: not at a site that is not a battleground
        var scn = DrawPhase("battleground", false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("kanan"), "Peek")); //test1
        scn.SkipToPhase(Phase.DRAW);
        scn.LSUseCardAction(scn.GetLSCard("kanan"), "Peek");
        assertTrue(scn.LSGetBPChoices().contains(scn.GetLSCard("momaw").getBlueprintId(true)));
        scn.LSDismissRevealedCards();
        Settle(scn);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("kanan"), "Peek")); //test2
        scn = DrawPhase("warroom", false);
        scn.SkipToPhase(Phase.DRAW);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("kanan"), "Peek")); //test3
    }

    @Test
    public void KananJarrusJediKnightDoesNotPeekIfHeMovedThisTurn() {
        var scn = DrawPhase("battleground", true);
        scn.SkipToPhase(Phase.DRAW);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("kanan"), "Peek"));
    }

    @Test
    public void KananJarrusJediKnightImmuneToAttritionLessThanFive() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("kanan"));
        assertEquals(5, AttritionImmunity(scn, scn.GetLSCard("kanan")), scn.epsilon);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
