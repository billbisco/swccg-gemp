package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_216_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("roar", "216_47");
                    put("chewie", "2_3"); // Chewbacca
                    put("wuta", "8_35");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("scout", "8_171"); // Tempest Scout (AT-ST)
                    put("trample", "3_138"); // Trample
                    put("st1", "1_194");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WookieeRoarStatsAreCorrect() {
        /**
         * Title: Wookiee Roar
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Interrupt, A New Hope, Episode I, Virtual Set 16
         * Set: Virtual Set 16
         * Lore: "GHRRRRAARRRRHG!"
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("roar").getBlueprint();

        assertEquals("Wookiee Roar", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("\"GHRRRRAARRRRHG!\"", card.getLore());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Battle(String hero) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(hero), scn.GetLSCard("luke"), scn.GetDSCard("st1"));
        scn.SkipToLSTurn(Phase.BATTLE);
        return scn;
    }

    @Test
    public void WookieeRoarDrawnForDestinyMakesYourWookieePowerPlusOne() {
        //test1: +1 until end of turn
        var scn = Battle("chewie");
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("roar"));
        int power = scn.GetPower(scn.GetLSCard("chewie"));
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 40 && scn.GetPower(scn.GetLSCard("chewie")) == power && scn.IsActiveBattle(); i++) {
            Step(scn);
        }
        assertEquals(power + 1, scn.GetPower(scn.GetLSCard("chewie"))); //test1
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
        StepTo(scn, VirtualTableScenario.LS, Phase.MOVE);
        assertEquals(power + 1, scn.GetPower(scn.GetLSCard("chewie")));
        scn.SkipToDSTurn();
        assertEquals(power, scn.GetPower(scn.GetLSCard("chewie")));
    }

    @Test
    public void WookieeRoarAddsOneDestinyToTotalPowerInBattleWithYourWookiee() {
        var scn = Battle("chewie");
        scn.MoveCardsToLSHand(scn.GetLSCard("roar"));
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        int power = scn.GetLSTotalPower();
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("roar"), "Add one destiny to power");
        scn.LSPlayCard(scn.GetLSCard("roar"), "Add one destiny to power");
        scn.PassAllResponses();
        scn.PrepareLSDestiny(6);
        for (int i = 0; i < 40 && scn.GetLSTotalPower() == power && scn.IsActiveBattle(); i++) Step(scn);
        assertEquals(power + 6, scn.GetLSTotalPower());
    }

    @Test
    public void WookieeRoarNeedsYourWookieeInBattleToAddDestiny() {
        var scn = Battle("trooper");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("roar"));
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 10 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("roar"), ""));
            Step(scn);
        }
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    private VirtualTableScenario Trampled(String target) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), scn.GetLSCard("trooper"), scn.GetDSCard("scout"));
        scn.MoveCardsToHand(scn.GetLSCard("roar"), scn.GetDSCard("trample"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("trample"));
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PrepareDSDestiny(7);
        return scn;
    }

    @Test
    public void WookieeRoarCancelsAttemptToTargetYourWookieeToBeLost() {
        var scn = Trampled("chewie");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("roar"), "Cancel targeting");
        scn.LSPlayCard(scn.GetLSCard("roar"), "Cancel targeting");
        scn.LSChooseCard(scn.GetLSCard("chewie"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chewie"));
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetLSCard("roar").getZone());
    }

    @Test
    public void WookieeRoarMayNotCancelTargetingOfAnotherSpecies() {
        var scn = Trampled("trooper");
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("roar"), "Cancel targeting"));
            Step(scn);
        }
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("trooper").getZone());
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
