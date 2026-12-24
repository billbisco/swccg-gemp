package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_032_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "1_71");
                    put("celebration", "8_46"); // Endor Celebration
                    put("luke", "1_19");
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("occupation", "221_32");
                    put("tatooine", "1_289"); // Tatooine
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("camp", "1_292"); // Tatooine: Jawa Camp
                    put("destroyer", "1_302");
                    put("terrik", "221_10"); // Captain Mod Terrik (unique trooper)
                    put("felth", "2_106"); // Trooper Davin Felth (unique trooper)
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("motti", "1_164");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TatooineOccupationStatsAreCorrect() {
        /**
         * Title: Tatooine Occupation
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Special Edition, Virtual Set 21
         * Set: Virtual Set 21
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("occupation").getBlueprint();

        assertEquals("Tatooine Occupation", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(boolean systemOccupied) {
        var scn = GetScenario();
        scn.StartGame();
        for (String location : new String[]{"tatooine", "cantina", "eisley", "camp"}) scn.MoveLocationToTable(scn.GetDSCard(location));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("occupation"));
        if (systemOccupied) scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"));
        return scn;
    }

    @Test
    public void TatooineOccupationMakesOpponentLoseOneForcePerSiteWithUniqueTrooper() {
        //Terrik and Felth count; the site with a non-unique trooper and the one with a unique Imperial do not
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("terrik"));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetDSCard("felth"));
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard("st1"), scn.GetDSCard("motti"));
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("occupation"), "lose 2 Force");
        for (int i = 0; i < 12 && scn.GetLSLostPileCount() < lost + 2; i++) Step(scn);
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        for (int i = 0; i < 20 && !scn.AwaitingDSDeployPhaseActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("occupation"), "lose"));
            Step(scn);
        }
        assertEquals(lost + 2, scn.GetLSLostPileCount()); //once
    }

    @Test
    public void TatooineOccupationHappensAtEndOfControlPhaseWhenNotUsed() {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("terrik"));
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void TatooineOccupationNeedsYouToOccupyTatooineSystem() {
        var scn = Start(false);
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("terrik"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("occupation"), "lose"));
        int lost = scn.GetLSLostPileCount();
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertEquals(lost, scn.GetLSLostPileCount());
    }

    private boolean MayBeTargetedBy(String interrupt, String... troopers) {
        var scn = Start(false);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        for (String card : troopers) scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard(card));
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetLSCard("trooper1"), scn.GetLSCard("trooper2"));
        scn.MoveCardsToLSHand(scn.GetLSCard(interrupt));
        scn.SkipToLSTurn(Phase.CONTROL);

        return scn.LSCardPlayAvailable(scn.GetLSCard(interrupt));
    }

    @Test
    public void TatooineOccupationIsImmuneToAlterAndEndorCelebrationWithThreeOfYourTroopersOnTatooine() {
        //test1: three troopers; test2: two (opponent's troopers do not count)
        for (String interrupt : new String[]{"alter", "celebration"}) {
            assertFalse(MayBeTargetedBy(interrupt, "terrik", "st1", "st2")); //test1
            assertTrue(MayBeTargetedBy(interrupt, "terrik", "st1", "motti")); //test2
        }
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
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
