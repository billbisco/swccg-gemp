package com.gempukku.swccgo.cards.set224.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_224_001_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("court", "110_6"); // Court Of The Vile Gangster
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("obiwan", "1_21");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("wrapped", "224_1");
                    put("mantell", "224_5"); // Ord Mantell ([Jabba's Palace])
                    put("mantellHoth", "3_151"); // Ord Mantell
                    put("kessel", "1_288");
                    put("bossk", "4_92"); // Bossk ([Dagobah])
                    put("boba", "5_91"); // Boba Fett ([Cloud City])
                    put("djas", "1_171"); // Djas Puhr
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void AllWrappedUpStatsAreCorrect() {
        /**
         * Title: All Wrapped Up
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Icons: Effect, Jabbas Palace, Virtual Set 24
         * Set: Virtual Set 24
         * Lore: A capture cable is a quick and effective way for bounty hunters to suddenly snare their target.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("wrapped").getBlueprint();

        assertEquals("All Wrapped Up", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals("A capture cable is a quick and effective way for bounty hunters to suddenly snare their target.", card.getLore());
        assertEquals(ExpansionSet.SET_24, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.JABBAS_PALACE);
            add(Icon.VIRTUAL_SET_24);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(boolean withEffect) {
        var scn = GetScenario();
        scn.StartGame();
        if (withEffect) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("wrapped"));
        return scn;
    }

    @Test
    public void AllWrappedUpDeploysOnTable() {
        var scn = Start(false);
        scn.MoveCardsToDSHand(scn.GetDSCard("wrapped"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("wrapped"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("wrapped"));
    }

    @Test
    public void AllWrappedUpDeploysJabbasPalaceOrdMantell() {
        var scn = Start(true);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("mantell"), scn.GetDSCard("mantellHoth"), scn.GetDSCard("kessel"));
        scn.DSUseCardAction(scn.GetDSCard("wrapped"), "Deploy Ord Mantell");
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("mantell")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("mantellHoth")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("kessel")));
        scn.DSChooseCard(scn.GetDSCard("mantell"));
        for (int i = 0; i < 6 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("mantell"));
    }

    @Test
    public void AllWrappedUpMakesDagobahAndCloudCityBountyHuntersForfeitPlusTwo() {
        //test1: [Dagobah] and [Cloud City] bounty hunters, no others; test2: not with Court Of The Vile Gangster on table
        for (boolean court : new boolean[]{false, true}) {
            var scn = Start(true);
            if (court) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("court"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bossk"), scn.GetDSCard("boba"), scn.GetDSCard("djas"));
            assertEquals(court ? 3 : 5, scn.GetForfeit(scn.GetDSCard("bossk"))); //test1 //test2
            assertEquals(court ? 6 : 8, scn.GetForfeit(scn.GetDSCard("boba")));
            assertEquals(4, scn.GetForfeit(scn.GetDSCard("djas")));
        }
    }

    private VirtualTableScenario ForfeitInBattle(String hunter, String target, boolean hunterThere) {
        var scn = Start(true);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard(target));
        scn.MoveCardsToLocation(hunterThere ? site : scn.GetLSStartingLocation(), scn.GetDSCard(hunter));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        for (int i = 0; i < 6 && !scn.LSHasCardChoiceAvailable(scn.GetLSCard(target)); i++) Step(scn);
        scn.LSChooseCard(scn.GetLSCard(target));
        return scn;
    }

    private boolean CaptureOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 8 && scn.IsActiveBattle(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("wrapped"), "Capture")) return true;
            Step(scn);
        }
        return false;
    }

    @Test
    public void AllWrappedUpCapturesCharacterAboutToBeForfeited() {
        var scn = ForfeitInBattle("djas", "han", true);
        assertTrue(CaptureOffered(scn));
        scn.DSUseCardAction(scn.GetDSCard("wrapped"), "Capture");
        ChooseWhenAsked(scn, VirtualTableScenario.DS, scn.GetLSCard("han"));
        ChooseWhenAsked(scn, VirtualTableScenario.DS, scn.GetDSCard("djas"));
        for (int i = 0; i < 12 && !scn.GetLSCard("han").isCaptive(); i++) Step(scn);
        assertTrue(scn.GetLSCard("han").isCaptive());
        assertEquals(scn.GetDSCard("djas"), scn.GetLSCard("han").getAttachedTo());
    }

    @Test
    public void AllWrappedUpLetsYouDeclineToCapture() {
        var scn = ForfeitInBattle("djas", "han", true);
        assertTrue(CaptureOffered(scn));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("han"));
    }

    @Test
    public void AllWrappedUpNeedsYourBountyHunterPresent() {
        //test1: the bounty hunter is at another site; test2: no bounty hunter
        assertFalse(CaptureOffered(ForfeitInBattle("djas", "han", false))); //test1
        assertFalse(CaptureOffered(ForfeitInBattle("vader", "han", true))); //test2
    }

    @Test
    public void AllWrappedUpIsImmuneToAlter() {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
    }

    private void ChooseWhenAsked(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !scn.HasCardChoiceAvailable(player, card); i++) Step(scn);
        scn.ChooseCards(player, card);
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
