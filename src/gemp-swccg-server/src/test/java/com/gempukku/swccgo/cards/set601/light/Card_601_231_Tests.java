package com.gempukku.swccgo.cards.set601.light;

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

public class Card_601_231_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("r3po", "601_231");
                    put("luke", "1_19");
                    put("blaster", "1_152"); // Blaster
                    put("leia", "1_17"); // (spy)
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("spy", "6_103"); // Fozec (spy)
                    put("tagge", "1_178"); // General Tagge (ability 3)
                    put("st1", "1_194");
                    put("st2", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void R3POArThreepioStatsAreCorrect() {
        /**
         * Title: R-3PO (Ar-Threepio)
         * Side: Light
         * Type: Droid
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 1
         * Forfeit: 3
         * Icons: Droid, Hoth, Legacy Block 8
         * Set: Virtual Block 8
         * Lore: Designed as a response to the threat of Imperial espionage droids. Joins a droid pool and uncovers spies. Has tattoo reading 'Thank The Maker' on left posterior plating.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("r3po").getBlueprint();

        assertEquals("R-3PO (Ar-Threepio)", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Designed as a response to the threat of Imperial espionage droids. Joins a droid pool and uncovers spies. Has tattoo reading 'Thank The Maker' on left posterior plating.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.HOTH);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void R3POIsDestinyPlusOneWhenDrawnForBattleDestiny() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("st1"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("r3po"));
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) Step(scn);
        assertEquals(3 + 1, scn.GetLSTotalDestiny());
    }

    @Test
    public void R3POIsDestinyPlusOneWhenDrawnForWeaponDestiny() {
        //test1: destiny 3 + 1 hits defense value 3
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("tagge"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        assertEquals(3, scn.GetDefense(scn.GetDSCard("tagge")));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("tagge"));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("r3po"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("tagge").isHit()); //test1
    }

    private VirtualTableScenario WithSpy(boolean undercover, boolean here) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("r3po"));
        scn.MoveCardsToLocation(here ? site : scn.GetLSStartingLocation(), scn.GetDSCard("spy"));
        if (undercover) scn.MakeCardGoUndercover(scn.GetDSCard("spy"));
        return scn;
    }

    @Test
    public void R3POWithOpponentsUndercoverSpyMakesOpponentLoseTwoForceInYourControlPhase() {
        //test1: 2 Force; test2: once
        var scn = WithSpy(true, true);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("r3po"), "lose 2 Force");
        for (int i = 0; i < 20 && !scn.AwaitingDSControlPhaseActions(); i++) Step(scn);
        assertEquals(lost + 2, scn.GetDSLostPileCount()); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost + 2, scn.GetDSLostPileCount()); //test2
    }

    @Test
    public void R3POLossHappensByItselfAtEndOfYourControlPhase() {
        var scn = WithSpy(true, true);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertEquals(lost + 2, scn.GetDSLostPileCount());
    }

    @Test
    public void R3PONeedsOpponentsSpyUndercoverHereInYourControlPhase() {
        //test1: not Undercover; test2: Undercover at another site; test3: not in opponent's control phase
        var scn = WithSpy(false, true);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("r3po"))); //test1
        scn = WithSpy(true, false);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("r3po"))); //test2
        scn = WithSpy(true, true);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("r3po"))); //test3
    }

    @Test
    public void R3POMayGoToUsedPileWhenSpyHereBreaksCover() {
        for (boolean take : new boolean[]{true, false}) {
            var scn = WithSpy(true, true);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSUseCardAction(scn.GetDSCard("spy"), "Break cover");
            PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("r3po"), "Used Pile");
            if (take) scn.LSUseCardAction(scn.GetLSCard("r3po"), "Used Pile");
            scn.PassAllResponses();
            assertEquals(take ? Zone.TOP_OF_USED_PILE : Zone.AT_LOCATION, scn.GetLSCard("r3po").getZone());
        }
    }

    private boolean MayGoToUsedPileWhenLost(boolean spyIsLost, boolean here) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(here ? site : scn.GetLSStartingLocation(), scn.GetLSCard("r3po"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(spyIsLost ? "leia" : "trooper"), scn.GetDSCard("tagge"), scn.GetDSCard("st1"), scn.GetDSCard("st2"), scn.GetDSCard("spy"));
        var victim = scn.GetLSCard(spyIsLost ? "leia" : "trooper");
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 60 && !scn.AwaitingLSBattleDamagePayment(); i++) Step(scn);
        scn.LSChooseCard(victim);
        for (int i = 0; i < 20 && scn.IsActiveBattle(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("r3po"), "Used Pile")) return true;
            Step(scn);
        }
        assertFalse(scn.IsActiveBattle());
        return false;
    }

    @Test
    public void R3POMayGoToUsedPileWhenSpyHereIsLost() {
        //test1: spy lost here; test2: another character lost here; test3: spy lost at another site
        assertTrue(MayGoToUsedPileWhenLost(true, true)); //test1
        assertFalse(MayGoToUsedPileWhenLost(false, true)); //test2
        assertFalse(MayGoToUsedPileWhenLost(true, false)); //test3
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
