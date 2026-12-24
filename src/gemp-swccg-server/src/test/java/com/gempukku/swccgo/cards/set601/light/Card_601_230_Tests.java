package com.gempukku.swccgo.cards.set601.light;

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

public class Card_601_230_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "601_230");
                    put("credits", "12_42"); // Credits Will Do Fine
                    put("junkyardLS", "12_87"); // Tatooine: Watto's Junkyard
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("saber", "1_157"); // Obi-Wan's Lightsaber
                    put("beru", "1_72"); // Beru Stew
                    put("quigon", "12_16"); // Master Qui-Gon
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("junkyard", "12_178"); // Tatooine: Watto's Junkyard
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ObiWanKenobiPadawanLearnerStatsAreCorrect() {
        /**
         * Title: Obi-Wan Kenobi, Padawan Learner
         * Side: Light
         * Type: Republic
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 6
         * Power: 6
         * Ability: 5
         * Forfeit: 8
         * Icons: Republic, Tatooine, Episode I, Warrior, Legacy Block 6
         * Keywords: Padawan
         * Persona: Obiwan
         * Set: Virtual Block 6
         * Lore: Qui-Gon Jinn's Padawan. Stayed behind to protect Queen Amidala when Qui-Gon left to explore Mos Espa, but was in constant communication should he be needed.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("obiwan").getBlueprint();

        assertEquals("Obi-Wan Kenobi, Padawan Learner", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals("Qui-Gon Jinn's Padawan. Stayed behind to protect Queen Amidala when Qui-Gon left to explore Mos Espa, but was in constant communication should he be needed.", card.getLore());
        assertTrue(card.hasPersona(Persona.OBIWAN));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PADAWAN);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int DeployCostTo(boolean tatooine) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLSHand(scn.GetLSCard("obiwan"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("obiwan"));
        scn.LSChooseCard(tatooine ? scn.GetLSCard("dunes") : scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.AT_LOCATION, scn.GetLSCard("obiwan"));
        return before - scn.GetLSForcePileCount();
    }

    @Test
    public void ObiWanKenobiPadawanLearnerDeploysMinusTwoOnTatooine() {
        assertEquals(4, DeployCostTo(true));
        assertEquals(6, DeployCostTo(false));
    }

    @Test
    public void ObiWanKenobiPadawanLearnerHasLandspeedTwoOnTatooine() {
        var scn = Start();
        var obiwan = scn.GetLSCard("obiwan");
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), obiwan);
        assertEquals(2, scn.game().getModifiersQuerying().getLandspeed(scn.gameState(), obiwan), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), obiwan);
        assertEquals(1, scn.game().getModifiersQuerying().getLandspeed(scn.gameState(), obiwan), scn.epsilon);
    }

    private VirtualTableScenario DrainAtJunkyard(boolean onTable) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("junkyardLS"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("credits"));
        scn.MoveCardsToLocation(scn.GetLSCard("junkyardLS"), scn.GetLSCard("trooper"));
        if (onTable) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("saber"), scn.GetLSCard("beru"), scn.GetLSCard("quigon"));
        scn.LSForceDrainAt(scn.GetLSCard("junkyardLS"));
        return scn;
    }

    private boolean TakeOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 40 && !scn.AwaitingDSControlPhaseActions(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("obiwan"), "Take card into hand")) return true;
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("credits"), "")) scn.LSUseCardAction(scn.GetLSCard("credits"));
            else Step(scn);
        }
        return false;
    }

    @Test
    public void ObiWanKenobiPadawanLearnerTakesNonCharacterCardWhenCardStackedOnCreditsWillDoFine() {
        var scn = DrainAtJunkyard(true);
        assertTrue(TakeOffered(scn));
        assertEquals(1, scn.GetStackedCards(scn.GetLSCard("credits")).size());
        scn.LSUseCardAction(scn.GetLSCard("obiwan"), "Take card into hand");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("saber")));
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("beru")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("quigon")));
        scn.LSChooseCard(scn.GetLSCard("saber"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("saber"));
    }

    private boolean LightTextCanceled(boolean there, boolean opponents) {
        var scn = Start();
        var junkyard = opponents ? scn.GetDSCard("junkyard") : scn.GetLSCard("junkyardLS");
        scn.MoveLocationToTable(junkyard);
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(there ? junkyard : scn.GetLSCard("dunes"), scn.GetLSCard("obiwan"));
        scn.SkipToPhase(Phase.CONTROL);
        var querying = scn.game().getModifiersQuerying();
        assertFalse(querying.isLocationGameTextCanceledForPlayer(scn.gameState(), junkyard, VirtualTableScenario.DS));
        return querying.isLocationGameTextCanceledForPlayer(scn.gameState(), junkyard, VirtualTableScenario.LS);
    }

    @Test
    public void ObiWanKenobiPadawanLearnerCancelsLightSideTextOfOpponentsWattosJunkyardWhileThere() {
        assertTrue(LightTextCanceled(true, true));
        assertFalse(LightTextCanceled(false, true));
        assertFalse(LightTextCanceled(true, false));
    }

    @Test
    public void ObiWanKenobiPadawanLearnerIsImmuneToAttritionLessThanFour() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("obiwan")), scn.epsilon);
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
