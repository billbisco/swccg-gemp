package com.gempukku.swccgo.cards.set218.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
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

public class Card_218_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("defense", "218_24");
                    put("outrider", "10_17"); // Outrider ([Independent] starship)
                    put("xwing", "1_146");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("jedi", "1_21"); // Obi-Wan Kenobi
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("evazan", "1_172"); // Dr. Evazan
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("st1", "1_194");
                    put("crew", "1_266"); // Scanning Crew
                    put("destructive", "5_139"); // End This Destructive Conflict
                    put("rifle", "1_312"); // Blaster Rifle
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LocalDefensePutThatDownStatsAreCorrect() {
        /**
         * Title: Local Defense & Put That Down
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Virtual Set 18
         * Set: Virtual Set 18
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("defense").getBlueprint();

        assertEquals("Local Defense & Put That Down", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void LocalDefenseTakesIndependentStarshipIntoHand() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("defense"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("defense"), "Take card");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, "outrider"));
        assertTrue(LSOnlySees(scn, "xwing"));
        scn.LSChooseCard(scn.GetLSCard("outrider"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("outrider"));
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetLSCard("defense").getZone());
    }

    private VirtualTableScenario AboutToBeLostToEvazan(String target) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(target), scn.GetDSCard("vader"), scn.GetDSCard("evazan"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("defense"));
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.DSChooseCard(scn.GetLSCard(target));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("evazan"), "");
        scn.DSUseCardAction(scn.GetDSCard("evazan"));
        scn.DSChooseCard(scn.GetLSCard(target));
        return scn;
    }

    @Test
    public void LocalDefenseMakesCharacterAboutToBeLostInWeaponsSegmentHitInstead() {
        //test1: stays on table and is hit; test2: may not be captured or lost until the damage segment
        var scn = AboutToBeLostToEvazan("luke");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("defense"), "'Hit'");
        scn.LSPlayCard(scn.GetLSCard("defense"), "'Hit'");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke")); //test1
        assertTrue(scn.GetLSCard("luke").isHit());
        assertFalse(Filters.canBeTargetedBy(scn.GetDSCard("evazan"), TargetingReason.TO_BE_LOST).accepts(scn.game(), scn.GetLSCard("luke"))); //test2
        assertFalse(Filters.canBeTargetedBy(scn.GetDSCard("evazan"), TargetingReason.TO_BE_CAPTURED).accepts(scn.game(), scn.GetLSCard("luke")));
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        assertTrue(Filters.canBeTargetedBy(scn.GetDSCard("evazan"), TargetingReason.TO_BE_LOST).accepts(scn.game(), scn.GetLSCard("luke")));
    }

    @Test
    public void LocalDefenseMayNotSaveJedi() {
        var scn = AboutToBeLostToEvazan("jedi");
        for (int i = 0; i < 10 && scn.GetLSCard("jedi").getZone() == Zone.AT_LOCATION; i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("defense"), "'Hit'"));
            Step(scn);
        }
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("jedi").getZone());
    }

    @Test
    public void LocalDefenseMayNotSaveCharacterForfeitedInDamageSegment() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("defense"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 40 && !scn.AwaitingLSBattleDamagePayment(); i++) Step(scn);
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        for (int i = 0; i < 10 && scn.GetLSCard("trooper").getZone() == Zone.AT_LOCATION; i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("defense"), "'Hit'"));
            Step(scn);
        }
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("trooper").getZone());
    }

    @Test
    public void LocalDefenseActivatesTwoForceIfOpponentPlayedInterruptDuringBattle() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetDSCard("st1"), scn.GetDSCard("rifle"));
        scn.MoveCardsToHand(scn.GetLSCard("defense"), scn.GetDSCard("destructive"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPlayCard(scn.GetDSCard("destructive"));
        ChooseWhenAsked(scn, VirtualTableScenario.DS, scn.GetDSCard("rifle"));
        ChooseWhenAsked(scn, VirtualTableScenario.DS, scn.GetLSCard("trooper"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("defense"), "Activate");
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("defense"), "Activate 2 Force");
        scn.PassAllResponses();
        assertEquals(force + 2, scn.GetLSForcePileCount());
    }

    @Test
    public void LocalDefenseActivatesNothingOutsideBattle() {
        var scn = Start();
        scn.MoveCardsToHand(scn.GetLSCard("defense"), scn.GetDSCard("crew"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("crew"));
        for (int i = 0; i < 10 && !scn.AwaitingLSControlPhaseActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("defense"), "Activate"));
            Step(scn);
        }
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void ChooseWhenAsked(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 20 && !scn.HasCardChoiceAvailable(player, card); i++) Step(scn);
        scn.ChooseCards(player, card);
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
