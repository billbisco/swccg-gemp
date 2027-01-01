package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "200_22");
                    put("credits", "12_42"); // Credits Will Do Fine
                    put("barriers", "12_59"); // Inconsequential Barriers ([Episode I] Interrupt)
                    put("might", "12_61"); // Might Of The Republic ([Episode I] Interrupt)
                    put("control", "12_57"); // Control ([Episode I] Interrupt)
                    put("beru", "1_72"); // Beru Stew (not [Episode I])
                    put("card1", "1_28");
                    put("saber", "11_49"); // Qui-Gon Jinn's Lightsaber
                    put("lukeSaber", "9_90"); // Luke's Lightsaber
                    put("swamp", "12_80"); // Naboo: Swamp ([Episode I])
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("visage", "213_16"); // Visage Of The Emperor
                    put("castle", "209_50"); // Mustafar: Vader's Castle
                    put("vader", "1_168");
                    put("tagge", "1_178");
                    put("st1", "1_194");
                    put("saberDS", "1_324"); // Vader's Lightsaber
                    put("disarmed", "1_214"); // Disarmed
                    put("beaten", "5_163"); // You Are Beaten
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MasterQuiGonStatsAreCorrect() {
        /**
         * Title: Master Qui-Gon
         * Side: Light
         * Type: Jedi Master
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 7
         * Power: 6
         * Ability: 7
         * Forfeit: 7
         * Icons: Jedi Master, Coruscant, Episode I, Warrior, Virtual Set 0
         * Persona: Quigon
         * Set: Virtual Set 0
         * Lore: Jedi Master currently not on the Council. Although he serves the Council well, there have been times when he has defied their wishes to pursue a path he believes is right.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("quigon").getBlueprint();

        assertEquals("Master Qui-Gon", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Jedi Master currently not on the Council. Although he serves the Council well, there have been times when he has defied their wishes to pursue a path he believes is right.", card.getLore());
        assertTrue(card.hasPersona(Persona.QUIGON));
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int DeployCostTo(String site) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveCardsToLSHand(scn.GetLSCard("quigon"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("quigon"));
        scn.LSChooseCard(site.equals("swamp") ? scn.GetLSCard("swamp") : scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.AT_LOCATION, scn.GetLSCard("quigon"));
        return before - scn.GetLSForcePileCount();
    }

    @Test
    public void MasterQuiGonDeploysMinusOneToEpisodeILocations() {
        assertEquals(6, DeployCostTo("swamp"));
        assertEquals(7, DeployCostTo("walkway"));
    }

    private VirtualTableScenario AfterForceLossFromVisage(boolean credits) {
        var scn = Start();
        var quigon = scn.GetLSCard("quigon");
        scn.MoveLocationToTable(scn.GetDSCard("castle"));
        scn.AttachCardsTo(scn.GetDSCard("castle"), scn.GetDSCard("visage"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), quigon);
        if (credits) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("credits"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card1"));
        StepTo(scn, VirtualTableScenario.LS, Phase.DRAW);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("barriers"), scn.GetLSCard("might"), scn.GetLSCard("control"), scn.GetLSCard("beru"));
        PassUntil(scn, VirtualTableScenario.LS, quigon, "from Reserve Deck");
        return scn;
    }

    @Test
    public void MasterQuiGonTakesEpisodeIInterruptAfterForceLossFromOpponentsEffect() {
        //test1: an [Episode I] Interrupt except Control; test2: only one of the two choices
        var scn = AfterForceLossFromVisage(true);
        var quigon = scn.GetLSCard("quigon");
        scn.LSUseCardAction(quigon, "from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("barriers"))); //test1
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("might")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("control")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("beru")));
        scn.LSChooseCard(scn.GetLSCard("barriers"));
        for (int i = 0; i < 10 && scn.GetCurrentPlayer().equals(VirtualTableScenario.LS); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, quigon, "Stack")); //test2
            Step(scn);
        }
        assertInHand(scn.GetLSCard("barriers"));
    }

    @Test
    public void MasterQuiGonPlacesCardUnderCreditsWillDoFine() {
        var scn = AfterForceLossFromVisage(true);
        scn.LSUseCardAction(scn.GetLSCard("quigon"), "Stack");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("credits"), scn.GetLSCard("card1")));
    }

    @Test
    public void MasterQuiGonNeedsCreditsWillDoFineOnTableToPlaceCard() {
        var scn = AfterForceLossFromVisage(false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("quigon"), "Stack"));
    }

    @Test
    public void MasterQuiGonIsNotOfferedAfterOtherForceLoss() {
        //test1: a Force drain is no Effect
        var scn = Start();
        var quigon = scn.GetLSCard("quigon");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), quigon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        int before = scn.GetLSLifeForceRemaining();
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, quigon, "from Reserve Deck"));
            Step(scn);
        }
        assertEquals(before - 1, scn.GetLSLifeForceRemaining()); //test1
    }

    private boolean MayBeTargetedBy(String card, String character) {
        var scn = Start();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(character), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard(character), scn.GetLSCard(character.equals("luke") ? "lukeSaber" : "saber"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saberDS"));
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.DSCardPlayAvailable(scn.GetDSCard(card));
    }

    @Test
    public void MasterQuiGonMayNotBeDisarmed() {
        assertFalse(MayBeTargetedBy("disarmed", "quigon"));
        assertTrue(MayBeTargetedBy("disarmed", "luke"));
    }

    @Test
    public void MasterQuiGonIsImmuneToYouAreBeaten() {
        for (String character : List.of("quigon", "luke")) {
            var scn = Start();
            var site = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard(character), scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saberDS"));
            scn.MoveCardsToDSHand(scn.GetDSCard("beaten"));
            scn.SkipToPhase(Phase.CONTROL);
            boolean mayTarget = scn.DSCardPlayAvailable(scn.GetDSCard("beaten"), "Prevent character from moving or battling");
            assertEquals(character.equals("luke"), mayTarget);
        }
    }

    @Test
    public void MasterQuiGonIsImmuneToAttrition() {
        var scn = Start();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"), scn.GetDSCard("tagge"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(7);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        assertEquals(7, scn.GetDSTotalDestiny());
        for (int i = 0; i < 30 && scn.IsActiveBattle(); i++) Step(scn);
        assertAtLocation(site, scn.GetLSCard("quigon"));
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

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
