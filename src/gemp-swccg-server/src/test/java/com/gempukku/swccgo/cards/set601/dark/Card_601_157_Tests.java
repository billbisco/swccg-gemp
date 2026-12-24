package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_157_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "1_71");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("artoo", "601_157");
                    put("plans", "601_73"); // A Sith's Plans
                    put("comlink", "1_201"); // Comlink (deploys on a character)
                    put("caller", "1_200"); // Caller (deploys on a character)
                    put("tanks", "1_203"); // Fusion Generator Supply Tanks (deploys on a starship)
                    put("maliss", "1_221"); // Ket Maliss ('skill' in game text)
                    put("pack", "1_219"); // Jawa Pack (no 'skill' in game text)
                    put("blaster", "1_317"); // Imperial Blaster
                    put("st1", "1_194");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void IveLostArtooStatsAreCorrect() {
        /**
         * Title: I've Lost Artoo!
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Effect, Legacy Block 1
         * Set: Legacy
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("artoo").getBlueprint();

        assertEquals("I've Lost Artoo!", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("artoo"));
        return scn;
    }

    @Test
    public void IveLostArtooDeploysOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("artoo"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("artoo"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("artoo"));
    }

    @Test
    public void IveLostArtooDeploysASithsPlansFromReserveDeck() {
        var scn = Start();
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("plans"));
        scn.DSUseCardAction(scn.GetDSCard("artoo"), "Deploy A Sith's Plans");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("plans"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetDSCard("plans")));
    }

    @Test
    public void IveLostArtooDoesNotDeployASithsPlansWhenItIsOnTable() {
        var scn = Start();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("plans"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("artoo"), "Deploy A Sith's Plans"));
    }

    private VirtualTableScenario TakeIntoHand(String... chosen) {
        var scn = Start();
        scn.SkipToPhase(Phase.CONTROL);
        for (String card : new String[]{"comlink", "caller", "tanks", "maliss", "pack", "blaster"}) scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(card));
        scn.DSUseCardAction(scn.GetDSCard("artoo"), "Take cards into hand");
        scn.PassAllResponses();
        for (String card : new String[]{"comlink", "caller", "maliss"}) assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card)));
        for (String card : new String[]{"tanks", "pack", "blaster"}) assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card)));
        if (chosen.length == 2) scn.DSChooseCards(scn.GetDSCard(chosen[0]), scn.GetDSCard(chosen[1]));
        else { 
            scn.DSChooseCard(scn.GetDSCard(chosen[0]));
            scn.DSChooseCard(scn.GetDSCard(chosen[0])); //the same again: no second card
        }
        scn.PassAllResponses();
        for (String card : chosen) assertInHand(scn.GetDSCard(card));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("artoo"), "Take cards into hand")); //once per game
        return scn;
    }

    @Test
    public void IveLostArtooTakesDeviceAndOrSkillEffectIntoHandOncePerGame() {
        TakeIntoHand("comlink", "maliss");
        TakeIntoHand("maliss");
        TakeIntoHand("caller");
    }

    private VirtualTableScenario LoseCharacter(boolean dark) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        var victim = dark ? scn.GetDSCard("st1") : scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(site, victim, dark ? scn.GetLSCard("luke") : scn.GetDSCard("vader"));
        scn.AttachCardsTo(victim, scn.GetDSCard("comlink"), scn.GetDSCard("maliss"), scn.GetDSCard("blaster"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        for (int i = 0; i < 60 && !(dark ? scn.AwaitingDSBattleDamagePayment() : scn.AwaitingLSBattleDamagePayment()); i++) Step(scn);
        if (dark) scn.DSPayBattleDamageFromCardInPlay(victim);
        else scn.LSPayBattleDamageFromCardInPlay(victim);
        scn.DSChooseCard(scn.GetDSCard("blaster"));
        scn.DSChooseCard(scn.GetDSCard("comlink"));
        if (dark) scn.DSChooseCard(scn.GetDSCard("maliss"));
        return scn;
    }

    @Test
    public void IveLostArtooPlacesDevicesAndEffectsOfYourLostCharacterInUsedPile() {
        var scn = LoseCharacter(true);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("artoo"), "Used Pile");
        scn.DSUseCardAction(scn.GetDSCard("artoo"), "Used Pile");
        scn.PassAllResponses();

        scn.DSChooseCard(scn.GetDSCard("comlink"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("comlink"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("maliss"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("blaster"));
    }

    @Test
    public void IveLostArtooMayBeDeclined() {
        var scn = LoseCharacter(true);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("artoo"), "Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("comlink"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("maliss"));
    }

    @Test
    public void IveLostArtooDoesNotRespondToOpponentsCharacter() {
        var scn = LoseCharacter(false);
        for (int i = 0; i < 20 && scn.IsActiveBattle(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("artoo"), "Used Pile"));
            Step(scn);
        }
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("comlink"));
    }

    @Test
    public void IveLostArtooIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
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

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
