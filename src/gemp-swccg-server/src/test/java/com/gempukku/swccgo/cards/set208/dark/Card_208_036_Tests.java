package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("projection", "15_47"); // Projection Of A Skywalker & Yarna d'al' Gargan
                    put("stew", "1_72"); // Beru Stew
                    put("stew2", "1_72"); // Beru Stew
                }},
                new HashMap<>() {{
                    put("myn", "208_36");
                    put("fear", "13_69"); // Fear Is My Ally (Starting Effect)
                    put("order", "13_54"); // Battle Order
                    put("elis", "1_243"); // Elis Helrot
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MynKyneughStatsAreCorrect() {
        /**
         * Title: Myn Kyneugh
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Deploy: 3
         * Power: 4
         * Ability: 3
         * Forfeit: 5
         * Icons: Imperial, Death Star Ii, Warrior, Virtual Set 8
         * Keywords: Royal Guard, Leader
         * Set: Virtual Set 8
         * Lore: Royal Guard leader. Remembers nothing of his past other than serving his Emperor. Early instructor of Kir Kanos and Carnor Jax.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("myn").getBlueprint();

        assertEquals("Myn Kyneugh", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Royal Guard leader. Remembers nothing of his past other than serving his Emperor. Early instructor of Kir Kanos and Carnor Jax.", card.getLore());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.DEATH_STAR_II);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROYAL_GUARD);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Deploy(boolean shieldUnderEffect) {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("fear"));
        if (shieldUnderEffect) scn.StackCardsOn(scn.GetDSCard("fear"), scn.GetDSCard("order"));
        else scn.MoveOutOfPlay(scn.GetDSCard("order"));
        scn.MoveCardsToDSHand(scn.GetDSCard("myn"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("myn"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 10 && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("myn"), "Defensive Shield") && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("myn"));
        return scn;
    }

    @Test
    public void MynKyneughWhenDeployedMayPlayDefensiveShieldFromUnderStartingEffect() {
        var scn = Deploy(true);
        scn.DSUseCardAction(scn.GetDSCard("myn"), "Defensive Shield");
        scn.DSChooseCard(scn.GetDSCard("order"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("order"));
    }

    @Test
    public void MynKyneughWhenDeployedMayDeclineToPlayDefensiveShield() {
        var scn = Deploy(true);
        assertTrue(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("myn"), "Defensive Shield"));
        scn.DSPass();
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("fear"), scn.GetDSCard("order")));
    }

    @Test
    public void MynKyneughWhenDeployedOffersNothingWithoutShieldUnderStartingEffect() {
        var scn = Deploy(false);
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("myn"), "Defensive Shield"));
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    private int DrainWithProjection(boolean opponentsSite) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        var site = opponentsSite ? scn.GetLSCard("dunes") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("myn"));
        scn.AttachCardsTo(site, scn.GetLSCard("projection"));
        scn.SkipToPhase(Phase.CONTROL);
        return DSDrain(scn, site);
    }

    @Test
    public void MynKyneughStopsReductionOfForceDrainsOnlyAtOpponentsBattleground() {
        assertEquals(1, DrainWithProjection(true));
        assertEquals(0, DrainWithProjection(false));
    }

    private VirtualTableScenario OpponentPlaysInterrupt(int force) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("myn"));
        scn.MoveCardsToLSHand(scn.GetLSCard("stew"), scn.GetLSCard("stew2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.DrainDSForcePileTo(force);
        scn.LSPlayCard(scn.GetLSCard("stew"));
        return scn;
    }

    @Test
    public void MynKyneughOncePerGameUsesOneForceToPlaceOpponentsInterruptOutOfPlay() {
        //test1: 1 Force; test2: that Interrupt is placed out of play and does nothing more; test3: once per game
        var scn = OpponentPlaysInterrupt(3);
        scn.DSUseCardAction(scn.GetDSCard("myn"), "out of play");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("stew")); //test2
        assertTrue(scn.GetDSUsedPileCount() >= 1); //test1
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.LSPlayCard(scn.GetLSCard("stew2"));
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("myn"), "out of play")); //test3
    }

    @Test
    public void MynKyneughMayLetOpponentsInterruptResolve() {
        var scn = OpponentPlaysInterrupt(3);
        assertTrue(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("myn"), "out of play"));
        scn.DSPass();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("stew"));
    }

    @Test
    public void MynKyneughNeedsOneForceToPlaceInterruptOutOfPlay() {
        var scn = OpponentPlaysInterrupt(0);
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("myn"), "out of play"));
    }

    @Test
    public void MynKyneughDoesNotPlaceYourOwnInterruptOutOfPlay() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("myn"));
        scn.MoveCardsToDSHand(scn.GetDSCard("elis"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.DSPlayCard(scn.GetDSCard("elis"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.DSChooseCard(scn.GetLSCard("dunes"));
        for (int i = 0; i < 10 && !scn.AwaitingLSControlPhaseActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("myn"), "out of play"));
            Step(scn);
        }
    }

    private int DSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
