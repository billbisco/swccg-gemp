package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_216_020_Tests {
    private static final StartingSetup LS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("agents", "112_1"); // Agents In The Court / No Love For The Empire
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rabble", "216_20");
                    put("might", "12_61");
                    put("senator1", "12_32");
                    put("senator2", "12_34");
                    put("rep", "10_12"); // Mirax Terrik (a Corellian)
                    put("repcopy", "10_12"); // Mirax Terrik
                    put("top", "1_146");
                    put("luke", "1_19");
                    put("nadon", "1_20"); // Momaw Nadon
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("senate", "12_167");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                LS_OUTSIDE_DECK, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AlienRabbleStatsAreCorrect() {
        /**
         * Title: Alien Rabble
         * Side: Light
         * Type: Alien
         * Uniqueness: DIAMOND_1
         * Destiny: 2
         * Deploy: 4
         * Power: 4
         * Ability: 2
         * Forfeit: 5
         * Icons: Alien, Warrior, Warrior, Warrior, Virtual Set 16
         * Set: Virtual Set 16
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("rabble").getBlueprint();

        assertEquals("Alien Rabble", card.getTitle());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.WARRIOR);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario WithRep(boolean backSideUp) {
        var scn = Start();
        scn.GetLSCard("agents").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(scn.GetLSCard("agents"));
        scn.gameState().setRep(VirtualTableScenario.LS, scn.GetLSCard("rep"));
        if (backSideUp) scn.gameState().flipCard(scn.game(), scn.GetLSCard("agents"), true);
        return scn;
    }

    @Test
    public void AlienRabbleHasYourRepsSpecies() {
        var scn = WithRep(false);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rabble"), scn.GetLSCard("nadon"));
        assertTrue(Filters.species(Species.CORELLIAN).accepts(scn.game(), scn.GetLSCard("rabble")));
        assertFalse(Filters.species(Species.ITHORIAN).accepts(scn.game(), scn.GetLSCard("rabble")));
        assertFalse(Filters.species(Species.CORELLIAN).accepts(scn.game(), scn.GetLSCard("nadon")));
    }

    private VirtualTableScenario DeployRabble(VirtualTableScenario scn) {
        scn.MoveCardsToLSHand(scn.GetLSCard("rabble"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("rabble"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 12 && !scn.AwaitingDSDeployPhaseActions() && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("rabble"), ""); i++) Step(scn);
        return scn;
    }

    @Test
    public void AlienRabbleWhenDeployedMayRetrieveRep() {
        var scn = WithRep(false);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("repcopy"), scn.GetLSCard("luke"));
        DeployRabble(scn);
        scn.LSUseCardAction(scn.GetLSCard("rabble"), "Retrieve");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("repcopy"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("repcopy"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"));
    }

    @Test
    public void AlienRabbleWhenDeployedMayPlaceRepStackedOnYourObjectiveInUsedPile() {
        var scn = WithRep(false);
        scn.StackCardsOn(scn.GetLSCard("agents"), scn.GetLSCard("repcopy"));
        DeployRabble(scn);
        scn.LSUseCardAction(scn.GetLSCard("rabble"), "Place stacked");
        scn.LSChooseCard(scn.GetLSCard("repcopy"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("repcopy"));
    }

    @Test
    public void AlienRabbleWhenDeployedMayDoOnlyOneOfTheTwoAndMayDecline() {
        //test1: after one, the other is not offered; test2: declined, both cards stay where they are
        var scn = WithRep(false);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"));
        scn.StackCardsOn(scn.GetLSCard("agents"), scn.GetLSCard("repcopy"));
        DeployRabble(scn);
        scn.LSUseCardAction(scn.GetLSCard("rabble"), "Place stacked");
        scn.LSChooseCard(scn.GetLSCard("repcopy"));
        for (int i = 0; i < 12 && !scn.AwaitingDSDeployPhaseActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("rabble"), "Retrieve")); //test1
            Step(scn);
        }
        scn = WithRep(false);
        scn.StackCardsOn(scn.GetLSCard("agents"), scn.GetLSCard("repcopy"));
        DeployRabble(scn);
        scn.LSPass();
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("agents"), scn.GetLSCard("repcopy"))); //test2
    }

    /** You use Tatooine: Marketplace to retrieve 1 Force. */
    private VirtualTableScenario Retrieve(boolean noLoveForTheEmpire) {
        var scn = WithRep(noLoveForTheEmpire);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rabble"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("nadon"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("top"));
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "etrieve");
        for (int i = 0; i < 12 && !scn.AwaitingDSControlPhaseActions() && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("rabble"), "Force Pile"); i++) Step(scn);
        return scn;
    }

    @Test
    public void AlienRabbleWithNoLoveForTheEmpireMayPlaceTopCardOfUsedPileOnForcePileWhenYouRetrieveForce() {
        var scn = Retrieve(true);
        int force = scn.GetLSForcePileCount(), used = scn.GetLSUsedPileCount();
        scn.LSUseCardAction(scn.GetLSCard("rabble"), "Force Pile");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
        assertEquals(used - 1, scn.GetLSUsedPileCount());
        scn = Retrieve(false);
        assertTrue(scn.AwaitingDSControlPhaseActions());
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    @Test
    public void AlienRabblePlacesTopCardOfUsedPileOnForcePileAfterTheLastCardOfARetrieval() {
        //test1: offered with both cards retrieved; test2: the last card retrieved goes to the Force Pile
        var scn = WithRep(true);
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetLSCard("senator1"), scn.GetLSCard("senator2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rabble"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("nadon"));
        scn.MoveCardsToLSHand(scn.GetLSCard("might"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"), scn.GetLSCard("top"));
        scn.LSPlayCard(scn.GetLSCard("might"), "Retrieve 2 Force");
        for (int i = 0; i < 20 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("rabble"), "Force Pile"); i++) Step(scn);
        assertEquals(0, scn.GetLSLostPileCount()); //test1
        scn.LSUseCardAction(scn.GetLSCard("rabble"), "Force Pile");
        scn.PassAllResponses();
        assertInZone(Zone.FORCE_PILE, scn.GetLSCard("luke")); //test2
        assertInZone(Zone.USED_PILE, scn.GetLSCard("top"));
    }
}
