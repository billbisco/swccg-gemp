package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("spy", "1_17"); // Leia Organa (a spy)
                    put("trooper", "1_28"); // Rebel Trooper
                    put("trooper2", "1_28"); // Rebel Trooper
                    put("ben", "15_9"); // Old Ben Kenobi
                }},
                new HashMap<>() {{
                    put("complex", "219_13");
                    put("capital", "219_11"); // Lothal: Advanced Projects Laboratory
                    put("leader", "9_113"); // Lord Vader (a leader)
                    put("follower", "1_194"); // Stormtrooper
                    put("bossk", "10_53"); // Vigo
                    put("react", "1_194"); // Stormtrooper
                    put("react2", "1_194"); // Stormtrooper
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LothalImperialComplexStatsAreCorrect() {
        /**
         * Title: Lothal: Imperial Complex
         * Side: Dark
         * Type: Location
         * Subtype: Site
         * Uniqueness: UNIQUE
         * Icons: Dark Force x2, Light Force x0, Interior Site, Planet, Scomp Link, Virtual Set 19
         * Set: Virtual Set 19
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("complex").getBlueprint();

        assertEquals("Lothal: Imperial Complex", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("complex"), Icon.DARK_FORCE));
        assertEquals(0, scn.GetIconCount(scn.GetDSCard("complex"), Icon.LIGHT_FORCE));
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_19);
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
        scn.MoveLocationToTable(scn.GetDSCard("complex"));
        scn.MoveLocationToTable(scn.GetDSCard("capital"));
        return scn;
    }

    @Test
    public void LothalImperialComplexLightSideSpiesMayNotDeployHereUnlessYouOccupy() {
        //test1: a spy may not deploy here; test2: may elsewhere; test3: others may; test4: may while you occupy
        for (boolean occupy : new boolean[]{false, true}) {
            var scn = Table();
            scn.MoveCardsToLocation(scn.GetDSCard("capital"), scn.GetLSCard("trooper"));
            scn.MoveCardsToLSHand(scn.GetLSCard("spy"), scn.GetLSCard("trooper2"));
            if (occupy) scn.MoveCardsToLocation(scn.GetDSCard("complex"), scn.GetLSCard("ben"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(8);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.LSDeployCard(scn.GetLSCard("spy"));
            assertEquals(occupy, scn.LSHasCardChoiceAvailable(scn.GetDSCard("complex"))); //test1, test4
            assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("capital"))); //test2
        }
    }

    private VirtualTableScenario LightBattle(String atComplex, boolean related) {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSCard("complex"), scn.GetDSCard(atComplex));
        var site = related ? scn.GetDSCard("capital") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("bossk"), scn.GetLSCard("ben"));
        scn.MoveCardsToDSHand(scn.GetDSCard("react"), scn.GetDSCard("react2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        for (int i = 0; i < 12 && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("complex"), "react") && !scn.LSDecisionAvailable("weapons segment action"); i++) Step(scn);
        return scn;
    }

    @Test
    public void LothalImperialComplexDarkSideControllingWithLeaderDeploysCardAsReactOncePerBattleAtRelatedSite() {
        var scn = LightBattle("leader", true);
        assertTrue(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("complex"), "react"));
        scn.DSUseCardAction(scn.GetDSCard("complex"), "react");
        for (int i = 0; i < 20 && !scn.LSDecisionAvailable("weapons segment action"); i++) {
            if (DSMayChoose(scn, "react") && scn.DSGetADParamAsList("cardId").contains(String.valueOf(scn.GetDSCard("react").getCardId()))) scn.DSChooseCard(scn.GetDSCard("react"));
            else {
                if (scn.GetDSCard("react").getZone() != Zone.HAND) assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("complex"), "react"));
                Step(scn);
            }
        }
        assertAtLocation(scn.GetDSCard("capital"), scn.GetDSCard("react"));
        assertInHand(scn.GetDSCard("react2"));
    }

    @Test
    public void LothalImperialComplexNoReactWithoutLeaderOrAtUnrelatedSite() {
        var scn = LightBattle("follower", true);
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("complex"), "react"));
        scn = LightBattle("leader", false);
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("complex"), "react"));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
