package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "200_23");
                    put("tatooine", "1_129"); // Tatooine: Docking Bay 94
                    put("credits", "12_42"); // Credits Will Do Fine
                    put("junkyard", "12_87"); // Tatooine: Watto's Junkyard (Light Side)
                    put("quigon", "200_146"); // Master Qui-Gon (V) (may stack a card on Credits Will Do Fine)
                    put("luke", "1_19");
                    put("backing", "1_72");
                    put("effect", "1_45");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("dsjunkyard", "12_178"); // Tatooine: Watto's Junkyard (Dark Side)
                    put("watto", "11_65"); // Watto
                    put("conference", "2_144");
                    put("visage", "4_135"); // Visage Of The Emperor
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("3_149"),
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
         * Icons: Republic, Tatooine, Episode I, Warrior, Virtual Set 0
         * Keywords: Padawan
         * Persona: Obiwan
         * Set: Virtual Set 0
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
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_0);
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

    @Test
    public void ObiWanKenobiPadawanLearnerDeploysMinusTwoOnTatooine() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLSHand(scn.GetLSCard("obiwan"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("obiwan"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("tatooine")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("tatooine"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void ObiWanKenobiPadawanLearnerHasLandspeedTwoOnTatooine() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("obiwan"));
        assertEquals(2, scn.GetLandspeed(scn.GetLSCard("obiwan")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        assertEquals(1, scn.GetLandspeed(scn.GetLSCard("obiwan")));
    }

    private VirtualTableScenario AfterCardStackedOnCredits() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("conference"));
        scn.AttachCardsTo(scn.GetDSCard("conference"), scn.GetDSCard("visage"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quigon"), scn.GetLSCard("obiwan"));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("credits"));
        scn.MoveCardsToLSHand(scn.GetLSCard("backing"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("quigon"), "Stack a card");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("obiwan")));
        scn.LSUseCardAction(scn.GetLSCard("quigon"), "Stack a card");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("obiwan"), "Take card");
        return scn;
    }

    @Test
    public void ObiWanKenobiPadawanLearnerTakesNonCharacterCardAfterCardStackedOnCreditsWillDoFine() {
        //test1: any card that is not a character; test2: no character
        var scn = AfterCardStackedOnCredits();
        scn.LSUseCardAction(scn.GetLSCard("obiwan"), "Take card");
        assertTrue(LSMayChoose(scn, "effect")); //test1
        assertTrue(LSOnlySees(scn, "luke")); //test2
        scn.LSChooseCard(scn.GetLSCard("effect"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("effect"));
    }

    private int LightTotalBattleDestiny(boolean obiwanThere) {
        var scn = Start();
        var junkyard = scn.GetDSCard("dsjunkyard");
        scn.MoveLocationToTable(junkyard);
        scn.MoveCardsToLocation(junkyard, scn.GetDSCard("watto"), scn.GetLSCard("luke"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(obiwanThere ? junkyard : scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(junkyard);
        scn.PrepareLSDestiny(5);
        for (int i = 0; i < 80 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) Step(scn);
        assertTrue(scn.IsReachedDamageSegment());
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void ObiWanKenobiPadawanLearnerCancelsLightSideGameTextOfOpponentsWattosJunkyardWhileThere() {
        //test1: Watto stops your battle destiny there; test2: with Obi-Wan there he does not
        assertEquals(0, LightTotalBattleDestiny(false)); //test1
        assertEquals(5, LightTotalBattleDestiny(true)); //test2
    }

    @Test
    public void ObiWanKenobiPadawanLearnerDoesNotCancelGameTextOfYourOwnWattosJunkyard() {
        var scn = Start();
        var junkyard = scn.GetLSCard("junkyard");
        scn.MoveLocationToTable(junkyard);
        var query = scn.game().getModifiersQuerying();
        float before = query.getForceGenerationFromLocation(scn.gameState(), junkyard, VirtualTableScenario.LS);
        scn.MoveCardsToLocation(junkyard, scn.GetLSCard("obiwan"));
        assertEquals(before + 2, query.getForceGenerationFromLocation(scn.gameState(), junkyard, VirtualTableScenario.LS), scn.epsilon);
    }

    @Test
    public void ObiWanKenobiPadawanLearnerIsImmuneToAttritionLessThanFour() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        assertEquals(4, AttritionImmunity(scn, scn.GetLSCard("obiwan")), scn.epsilon);
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
