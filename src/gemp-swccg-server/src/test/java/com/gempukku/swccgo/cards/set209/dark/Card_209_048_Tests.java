package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_209_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("saber", "3_71"); // Anakin's Lightsaber (forfeit = 0 when hit)
                    put("reySaber", "209_10"); // Rey With Lightsaber
                    put("disarmed", "1_48");
                    put("sense", "1_109");
                    put("wolfman", "1_30");
                    put("obiwan", "1_21");
                    put("site", "5_80"); // Cloud City: Guest Quarters
                }},
                new HashMap<>() {{
                    put("sacrifice", "209_48");
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("vader", "1_168");
                    put("core", "1_283"); // Death Star: Central Core (interior, no Light Side Force icon)
                    put("war", "1_287"); // Death Star: War Room
                    put("sea", "1_290"); // Tatooine: Cantina (interior battleground)
                    put("plains", "3_148"); // Hoth: Ice Plains (exterior, no Light Side Force icon)
                    put("rifle", "1_312");
                }},
                30, 30, StartingSetup.LSStartingLocation("5_79"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LanaDobreedSacrificeStatsAreCorrect() {
        /**
         * Title: Lana Dobreed & Sacrifice
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Coruscant, Episode I, Virtual Set 9
         * Set: Virtual Set 9
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("sacrifice").getBlueprint();

        assertEquals("Lana Dobreed & Sacrifice", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private void LSFiresAtStormtrooper(VirtualTableScenario scn, PhysicalCardImpl weapon) {
        scn.LSUseCardAction(weapon, "Fire");
        scn.LSChooseCard(scn.GetDSCard("st1"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("sacrifice"), "Prevent forfeit");
    }

    private VirtualTableScenario BattleWithAnakinsLightsaber() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("obiwan"), scn.GetDSCard("st1"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sacrifice"));
        scn.SkipToLSTurn();
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(6);
        return scn;
    }

    private void PlayBattleUntilAttrition(VirtualTableScenario scn) {
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PrepareLSDestiny(6);
        for (int i = 0; i < 40 && !scn.AwaitingDSAttritionPayment(); i++) Step(scn);
        assertTrue(scn.AwaitingDSAttritionPayment());
    }

    @Test
    public void LanaDobreedSacrificeProtectsForfeitOfCharacterAboutToBeHit() {
        //test1: costs 1 Force; test2: the forfeit is not reduced; test3: the character may not satisfy attrition
        var scn = BattleWithAnakinsLightsaber();
        LSFiresAtStormtrooper(scn, scn.GetLSCard("saber"));
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("sacrifice"), "Prevent forfeit");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test1
        assertTrue(scn.GetDSCard("st1").isHit());
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("st1"))); //test2
        assertInZone(Zone.USED_PILE, scn.GetDSCard("sacrifice"));
        PlayBattleUntilAttrition(scn);
        int attrition = scn.GetUnpaidDSAttrition();
        scn.DSPayAttritionFromCardInPlay(scn.GetDSCard("st1"));
        scn.PassAllResponses();
        assertEquals(attrition, scn.GetUnpaidDSAttrition()); //test3
    }

    @Test
    public void LanaDobreedSacrificeNotPlayedLeavesForfeitReduced() {
        var scn = BattleWithAnakinsLightsaber();
        LSFiresAtStormtrooper(scn, scn.GetLSCard("saber"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("st1").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("st1")));
        assertInHand(scn.GetDSCard("sacrifice"));
    }

    @Test
    public void LanaDobreedSacrificeIsFreeAgainstPermanentWeapon() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("reySaber"), scn.GetDSCard("st1"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sacrifice"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(6);
        LSFiresAtStormtrooper(scn, scn.GetLSCard("reySaber"));
        scn.DrainDSForcePileTo(0);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("sacrifice"), "Prevent forfeit"));
        scn.DSPlayCard(scn.GetDSCard("sacrifice"), "Prevent forfeit");
        scn.PassAllResponses();
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("st1")));
    }

    private VirtualTableScenario OpponentPlaysDisarmed() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("rifle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("disarmed"), scn.GetLSCard("sense"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sacrifice"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSDeployCard(scn.GetLSCard("disarmed"));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        return scn;
    }

    @Test
    public void LanaDobreedSacrificeCancelsDisarmedAndMayNotBeSensed() {
        var scn = OpponentPlaysDisarmed();
        scn.DSPlayCard(scn.GetDSCard("sacrifice"));
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("sense"), ""));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("disarmed"));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetDSCard("rifle")));
    }

    @Test
    public void LanaDobreedSacrificeCancelsDisarmedAlreadyOnCharacter() {
        var scn = OpponentPlaysDisarmed();
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetLSCard("disarmed")));
        int power = scn.GetPower(scn.GetDSCard("vader"));
        scn.DSPlayCard(scn.GetDSCard("sacrifice"), "Cancel Disarmed");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("disarmed"));
        assertEquals(power + 1, scn.GetPower(scn.GetDSCard("vader")));
    }

    @Test
    public void LanaDobreedSacrificeCancelsReact() {
        var scn = Start();
        var walkway = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(scn.GetLSCard("site"));
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSCard("site"), scn.GetLSCard("wolfman"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sacrifice"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(walkway);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("wolfman"), "react");
        scn.LSUseCardAction(scn.GetLSCard("wolfman"), "react");
        scn.LSChooseCard(walkway);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("sacrifice"), "Cancel 'react'");
        scn.DSPlayCard(scn.GetDSCard("sacrifice"), "Cancel 'react'");
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("site"), scn.GetLSCard("wolfman"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("sacrifice"));
    }

    private VirtualTableScenario ReadyToTransport(int force) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        scn.MoveLocationToTable(scn.GetDSCard("war"));
        scn.MoveLocationToTable(scn.GetDSCard("sea"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSCard("core"), scn.GetDSCard("st1"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard("war"), scn.GetDSCard("st2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sacrifice"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("sacrifice")));
        scn.SkipToPhase(Phase.MOVE);
        scn.DrainDSForcePileTo(0);
        scn.DSActivateForceCheat(force);
        scn.DSPlayCard(scn.GetDSCard("sacrifice"), "'Transport'");
        scn.DSChooseCard(scn.GetDSCard("core"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("sea"), scn.GetDSCard("plains")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("war")));
        scn.DSChooseCard(scn.GetDSCard("plains"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("st2"), scn.GetLSCard("luke")));
        scn.PrepareDSDestiny(2);
        scn.DSChooseCards(scn.GetDSCard("st1"), scn.GetDSCard("vader"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void LanaDobreedSacrificeTransportsCharactersForDestinyInForce() {
        //test1: exterior or battleground sites only, your characters at the one site only (checked on the way)
        //test2: the destiny draw is what it costs, and the characters arrive
        var scn = ReadyToTransport(5);
        int force = scn.GetDSForcePileCount();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertAtLocation(scn.GetDSCard("plains"), scn.GetDSCard("st1"), scn.GetDSCard("vader"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("sacrifice"));
    }

    @Test
    public void LanaDobreedSacrificeIsLostWhenTransportIsDeclined() {
        var scn = ReadyToTransport(5);
        int force = scn.GetDSForcePileCount();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertAtLocation(scn.GetDSCard("core"), scn.GetDSCard("st1"), scn.GetDSCard("vader"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("sacrifice"));
    }

    @Test
    public void LanaDobreedSacrificeIsLostWhenTransportIsUnaffordable() {
        var scn = ReadyToTransport(1);
        assertAtLocation(scn.GetDSCard("core"), scn.GetDSCard("st1"), scn.GetDSCard("vader"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("sacrifice"));
        assertEquals(1, scn.GetDSForcePileCount());
    }

    @Test
    public void LanaDobreedSacrificeDoesNotTransportDuringOpponentsMovePhase() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("st1"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sacrifice"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("sacrifice")));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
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
