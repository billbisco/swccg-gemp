package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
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

public class Card_200_146_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "200_146");
                    put("junkyard", "12_87"); // Tatooine: Watto's Junkyard ([Episode I])
                    put("odds", "11_31"); // Changing The Odds ([Episode I] Interrupt)
                    put("wookiee", "215_16"); // Let The Wookiee Win (V) ([Episode I] beside its text)
                    put("control", "12_57"); // Control ([Episode I])
                    put("credits", "12_42"); // Credits Will Do Fine
                    put("sense", "1_109");
                    put("backing", "1_11");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("visage", "4_135"); // Visage Of The Emperor
                    put("conference", "2_144"); // Death Star: Conference Room
                    put("vader", "1_168");
                    put("st1", "1_194");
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

    @Test
    public void MasterQuiGonDeploysMinusOneToEpisodeILocations() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("junkyard"));
        scn.MoveCardsToLSHand(scn.GetLSCard("quigon"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(6, scn.GetLSForcePileCount());
        scn.LSDeployCard(scn.GetLSCard("quigon"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("junkyard")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
    }

    private VirtualTableScenario AfterVisage(boolean credits) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("conference"));
        scn.AttachCardsTo(scn.GetDSCard("conference"), scn.GetDSCard("visage"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quigon"));
        if (credits) scn.MoveCardsToSideOfTable(scn.GetLSCard("credits"));
        scn.MoveCardsToLSHand(scn.GetLSCard("backing"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("quigon"), "Take card");
        return scn;
    }

    @Test
    public void MasterQuiGonTakesEpisodeIInterruptExceptControlAfterLosingForceToOpponentsEffect() {
        //test1: [Episode I] Interrupt; test2: not Control, not an Interrupt without [Episode I], not another [Episode I] card
        var scn = AfterVisage(false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("quigon"), "Stack a card"));
        scn.LSUseCardAction(scn.GetLSCard("quigon"), "Take card");
        assertTrue(LSMayChoose(scn, "odds")); //test1
        assertTrue(LSMayChoose(scn, "wookiee"));
        assertTrue(LSOnlySees(scn, "control")); //test2
        assertTrue(LSOnlySees(scn, "sense"));
        assertTrue(LSOnlySees(scn, "junkyard"));
        scn.LSChooseCard(scn.GetLSCard("odds"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("odds"));
    }

    @Test
    public void MasterQuiGonMayPlaceCardFromHandUnderCreditsWillDoFineInstead() {
        //test1: card is stacked; test2: may not also take a card
        var scn = AfterVisage(true);
        scn.LSUseCardAction(scn.GetLSCard("quigon"), "Stack a card");
        assertTrue(scn.IsStackedOn(scn.GetLSCard("credits"), scn.GetLSCard("backing"))); //test1
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("quigon"), "Take card")); //test2
        scn.PassAllResponses();
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("quigon"), "Take card"));
    }

    @Test
    public void MasterQuiGonDoesNothingAfterForceDrain() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("quigon"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(site);
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("quigon"), "Take card"));
            Step(scn);
        }
        assertTrue(scn.GetLSLostPileCount() > lost);
    }

    @Test
    public void MasterQuiGonMayNotBeDisarmed() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quigon"), scn.GetLSCard("luke"));
        assertFalse(Filters.canBeTargetedBy(scn.GetDSCard("vader"), TargetingReason.TO_BE_DISARMED).accepts(scn.game(), scn.GetLSCard("quigon")));
        assertTrue(Filters.canBeTargetedBy(scn.GetDSCard("vader"), TargetingReason.TO_BE_DISARMED).accepts(scn.game(), scn.GetLSCard("luke")));
    }

    @Test
    public void MasterQuiGonIsImmuneToYouAreBeatenAndAttrition() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quigon"));
        assertTrue(ImmuneTo(scn, scn.GetLSCard("quigon"), Title.You_Are_Beaten));
        assertEquals(Float.MAX_VALUE, AttritionImmunity(scn, scn.GetLSCard("quigon")), scn.epsilon);
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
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
