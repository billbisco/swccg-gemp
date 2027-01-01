package com.gempukku.swccgo.cards.set218.light;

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
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fall", "218_19");
                    put("luke", "9_24"); // Luke Skywalker, Jedi Knight
                    put("obiwan", "13_33"); // Obi-Wan Kenobi, Jedi Knight
                    put("jedi", "1_21"); // Obi-Wan Kenobi
                    put("hallway", "14_51"); // Naboo: Theed Palace Hallway
                    put("momaw", "1_20");
                    put("mace", "14_18"); // Mace Windu, Jedi Master
                    put("handle", "13_46"); // We'll Handle This / Duel Of The Fates
                }},
                new HashMap<>() {{
                    put("scum", "6_149");
                    put("chamber", "6_162");
                    put("weequay", "6_131");
                    put("motti", "1_164"); // (leader)
                    put("maul", "11_54"); // Darth Maul (Dark Jedi, may duel)
                    put("storm", "1_194");
                    put("storm2", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void FallOfTheLegendStatsAreCorrect() {
        /**
         * Title: Fall Of The Legend
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 6
         * Icons: Interrupt, Cloud City, Virtual Set 18
         * Set: Virtual Set 18
         * Lore: Luke had a falling out with his estranged father.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("fall").getBlueprint();

        assertEquals("Fall Of The Legend", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals("Luke had a falling out with his estranged father.", card.getLore());
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetLSCard("handle"));
        scn.StartGame();
        return scn;
    }

    private boolean TakeOfferedWhenLost(String lost) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("mace"), scn.GetDSCard(lost));
        scn.MoveCardsToLSHand(scn.GetLSCard("fall"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("momaw"));
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(0);
        for (int i = 0; i < 60 && !scn.DSDecisionAvailable("Choose Force to lose or a card from battle"); i++) Step(scn);
        scn.DSChooseCard(scn.GetDSCard(lost));
        boolean offered = OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("fall"), "Take", scn::AwaitingDSBattlePhaseActions);
        if (offered) {
            scn.LSPlayCard(scn.GetLSCard("fall"), "Take");
            for (int i = 0; i < 20 && !LSMayChoose(scn, "momaw"); i++) Step(scn);
            scn.LSChooseCard(scn.GetLSCard("momaw"));
            for (int i = 0; i < 20 && !scn.GetLSHand().contains(scn.GetLSCard("momaw")); i++) Step(scn);
            assertInHand(scn.GetLSCard("momaw"));
            for (int i = 0; i < 20 && scn.GetLSCard("fall").getZone() == Zone.VOID; i++) Step(scn);
            assertInZone(Zone.USED_PILE, scn.GetLSCard("fall"));
        }
        return offered;
    }

    @Test
    public void FallOfTheLegendTakesCardFromUsedPileIfOpponentJustLostDarkJediOrLeader() {
        assertTrue(TakeOfferedWhenLost("maul"));
        assertTrue(TakeOfferedWhenLost("motti"));
        assertFalse(TakeOfferedWhenLost("storm"));
    }

    @Test
    public void FallOfTheLegendMakesOpponentWhoJustRetrievedForceLoseOneForce() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        scn.MoveCardsToLSHand(scn.GetLSCard("fall"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("motti"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "etrieve");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("fall"), "lose 1");
        assertEquals(0, scn.GetDSLostPileCount());
        scn.LSPlayCard(scn.GetLSCard("fall"), "lose 1");
        Settle(scn);
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void FallOfTheLegendDoesNotPunishYourOwnRetrieval() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("fall"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("momaw"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "etrieve");
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("fall"), "", scn::AwaitingDSControlPhaseActions));
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void FallOfTheLegendCancelsJustInitiatedDuelForTwoForce() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"), scn.GetLSCard("jedi"));
        scn.MoveCardsToLSHand(scn.GetLSCard("fall"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("maul"));
        for (int i = 0; i < 20 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("fall"), "Cancel duel"); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("jedi"))) scn.DSChooseCard(scn.GetLSCard("jedi"));
            else Step(scn);
        }
        scn.LSPlayCard(scn.GetLSCard("fall"), "Cancel duel");
        Settle(scn);
        assertEquals(2, scn.GetLSLostPileCount());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"), scn.GetLSCard("jedi"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("fall"));
    }

    @Test
    public void FallOfTheLegendCancelsLightsaberCombatForThreeForceDuringYourMovePhase() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("hallway"));
        scn.MoveCardsToLocation(scn.GetLSCard("hallway"), scn.GetLSCard("obiwan"), scn.GetDSCard("maul"));
        scn.GetLSCard("handle").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(scn.GetLSCard("handle"));
        scn.gameState().flipCard(scn.game(), scn.GetLSCard("handle"), true);
        scn.MoveCardsToLSHand(scn.GetLSCard("fall"));
        StepTo(scn, VirtualTableScenario.LS, Phase.MOVE);
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("handle"), "Initiate lightsaber combat");
        for (int i = 0; i < 20 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("fall"), "Cancel lightsaber combat"); i++) {
            if (LSMayChoose(scn, "obiwan")) scn.LSChooseCard(scn.GetLSCard("obiwan"));
            else if (mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("maul"))) scn.LSChooseCard(scn.GetDSCard("maul"));
            else Step(scn);
        }
        scn.LSPlayCard(scn.GetLSCard("fall"), "Cancel lightsaber combat");
        Settle(scn);
        assertEquals(lost + 3, scn.GetLSLostPileCount());
        assertEquals(0, scn.GetDSLostPileCount());
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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

    @Test
    public void FallOfTheLegendMayBePlayedOnceAfterTheLastCardOfARetrieval() {
        //test1: both cards were retrieved when it is offered; test2: the Force lost is not retrieved again
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.AttachCardsTo(scn.GetDSCard("chamber"), scn.GetDSCard("scum")); // retrieves 2 Force when you initiate battle
        scn.MoveCardsToLocation(site, scn.GetDSCard("weequay"), scn.GetLSCard("momaw"));
        scn.MoveCardsToLSHand(scn.GetLSCard("fall"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("motti"), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("fall"), "lose 1");
        assertEquals(0, scn.GetDSLostPileCount()); //test1
        scn.LSPlayCard(scn.GetLSCard("fall"), "lose 1");
        for (int i = 0; i < 40 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        assertEquals(1, scn.GetDSLostPileCount()); //test2
    }
}
