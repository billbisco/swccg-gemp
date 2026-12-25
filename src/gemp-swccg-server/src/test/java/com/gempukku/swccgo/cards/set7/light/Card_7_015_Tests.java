package com.gempukku.swccgo.cards.set7.light;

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
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("merchant", "7_15");
                    put("speeders", "1_112");
                    put("astromech", "2_15");
                    put("second", "1_24");
                    put("xwing", "2_71");
                    put("trooper", "1_28");
                    put("lost", "1_28");
                }},
                new HashMap<>() {{
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DroidMerchantStatsAreCorrect() {
        /**
         * Title: Droid Merchant
         * Side: Light
         * Type: Alien
         * Uniqueness: RESTRICTED_3
         * Destiny: 3
         * Deploy: 1
         * Power: 1
         * Ability: 2
         * Forfeit: 3
         * Icons: Alien, Special Edition
         * Set: Special Edition
         * Lore: Careful manipulator of funds and Imperial taxation codes. Buys droids from Jawas and sells them to the Alliance.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("merchant").getBlueprint();

        assertEquals("Droid Merchant", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Careful manipulator of funds and Imperial taxation codes. Buys droids from Jawas and sells them to the Alliance.", card.getLore());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Deploys(String card, boolean aboard) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("merchant"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard(card), scn.GetLSCard("second"));
        LSReady(scn, 10);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost"));
        scn.LSDeployCard(scn.GetLSCard(card));
        Pick(scn, VirtualTableScenario.LS, aboard ? scn.GetLSCard("xwing") : scn.GetLSStartingLocation());
        return scn;
    }

    @Test
    public void DroidMerchantActivatesOneForceWhenYouDeployDroidOncePerGame() {
        //test1: 1 Force; test2: not for retrieving when the droid is not aboard a starfighter; test3: once per game
        var scn = Deploys("astromech", false);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("merchant"), "Activate 1 Force");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("merchant"), "Retrieve")); //test2
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("merchant"), "Activate 1 Force");
        Settle(scn);
        assertEquals(force + 1, scn.GetLSForcePileCount()); //test1
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("second"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("merchant"), "Activate", scn::AwaitingDSDeployPhaseActions)); //test3
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("second"));
    }

    private void Pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++) Step(scn);
        if (player.equals(VirtualTableScenario.LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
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
    public void SpaceportSpeedersMayBePlayedAtSameSiteAsDroidMerchant() {
        //test1: droid at another site; test2: droid here is sold: 2 + 1 Force
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("merchant"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("astromech"));
        scn.MoveCardsToLSHand(scn.GetLSCard("speeders"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("speeders"))); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("astromech"));
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(scn.GetLSCard("speeders"));
        scn.LSChooseCard(scn.GetLSCard("astromech"));
        Settle(scn);
        assertEquals(force + 3, scn.GetLSForcePileCount()); //test2
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("astromech")));
    }

    @Test
    public void DroidMerchantRetrievesOneForceWhenYouDeployAstromechToStarfighter() {
        var scn = Deploys("astromech", true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("merchant"), "Retrieve 1 Force");
        scn.LSUseCardAction(scn.GetLSCard("merchant"), "Retrieve 1 Force");
        Settle(scn);
        assertFalse(scn.GetLSLostPile().contains(scn.GetLSCard("lost")));
        assertTrue(scn.IsAboard(scn.GetLSCard("xwing"), scn.GetLSCard("astromech")));
    }
}
