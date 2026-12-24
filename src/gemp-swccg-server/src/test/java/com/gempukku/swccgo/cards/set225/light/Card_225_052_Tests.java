package com.gempukku.swccgo.cards.set225.light;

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

public class Card_225_052_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("panno", "225_52");
                    put("planning", "221_6"); // Strike Planning (V)
                    put("oldPlanning", "9_41"); // Strike Planning (not [Set 21])
                    put("scout1", "3_16"); // Rebel Scout
                    put("scout2", "3_16");
                    put("scout3", "3_16");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("luke", "1_19");
                    put("card1", "1_72");
                    put("card2", "1_75");
                }},
                new HashMap<>() {{
                    put("adjacent", "3_144"); // Hoth: Defensive Perimeter
                    put("bike", "8_169"); // Speeder Bike (may move as a 'react')
                    put("biker", "8_92"); // Biker Scout Trooper
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("3_149"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MajorPannoStatsAreCorrect() {
        /**
         * Title: Major Panno
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 4
         * Icons: Rebel, Death Star Ii, Warrior, Virtual Set 25
         * Keywords: Scout
         * Species: Dresselian
         * Set: Virtual Set 25
         * Lore: Male Dresselian scout. Former commando. Tactician. Works with General Madine to plan logistics of strike operations.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("panno").getBlueprint();

        assertEquals("Major Panno", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Male Dresselian scout. Former commando. Tactician. Works with General Madine to plan logistics of strike operations.", card.getLore());
        assertEquals(Species.DRESSELIAN, card.getSpecies());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.DEATH_STAR_II);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private boolean OpponentMayReact(boolean pannoThere) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("st1"));
        if (pannoThere) scn.MoveCardsToLocation(site, scn.GetLSCard("panno"));
        scn.MoveLocationToTable(scn.GetDSCard("adjacent"));
        scn.MoveCardsToLocation(scn.GetDSCard("adjacent"), scn.GetDSCard("bike"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("biker"));
        scn.DSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        for (int i = 0; i < 10 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("bike"), "")) return true;
            Step(scn);
        }
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return false;
    }

    @Test
    public void MajorPannoStopsOpponentFromReactingToSameSite() {
        assertTrue(OpponentMayReact(false));
        assertFalse(OpponentMayReact(true));
    }

    @Test
    public void MajorPannoMakesYourScoutsHereImmuneToTrample() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("panno"), scn.GetLSCard("scout1"), scn.GetLSCard("trooper"), scn.GetDSCard("biker"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("scout2"));
        assertTrue(ImmuneTo(scn, scn.GetLSCard("panno"), Title.Trample));
        assertTrue(ImmuneTo(scn, scn.GetLSCard("scout1"), Title.Trample));
        assertFalse(ImmuneTo(scn, scn.GetLSCard("trooper"), Title.Trample));
        assertFalse(ImmuneTo(scn, scn.GetLSCard("scout2"), Title.Trample));
        assertFalse(ImmuneTo(scn, scn.GetDSCard("biker"), Title.Trample));
    }

    private VirtualTableScenario DeployPhaseWith(String planning) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("panno"));
        if (planning != null) scn.MoveCardsToSideOfTable(scn.GetLSCard(planning));
        scn.MoveCardsToLSHand(scn.GetLSCard("card1"), scn.GetLSCard("card2"), scn.GetLSCard("scout1"), scn.GetLSCard("scout2"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(6);
        return scn;
    }

    private int CostToDeploy(VirtualTableScenario scn, String card) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard(card));
        scn.DSPass();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void MajorPannoNextScoutYouDeployThisTurnIsDeployMinusOne() {
        //test1: the chosen card goes to the Used Pile; test2: other characters keep their cost
        //test3: next scout -1; test4: the scout after that not; test5: once per turn
        var scn = DeployPhaseWith("planning");
        scn.LSUseCardAction(scn.GetLSCard("panno"), "Place card from hand");
        scn.LSChooseCard(scn.GetLSCard("card1"));
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card1").getZone()); //test1
        scn.DSPass();
        assertEquals(1, CostToDeploy(scn, "trooper")); //test2
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("panno"), "Place card from hand")); //test5
        assertEquals(1, CostToDeploy(scn, "scout1")); //test3
        assertEquals(2, CostToDeploy(scn, "scout2")); //test4
    }

    @Test
    public void MajorPannoDiscountEndsWithTheTurn() {
        //test1: unused discount is gone in your next turn; test2: may be used again in that turn
        var scn = DeployPhaseWith("planning");
        scn.LSUseCardAction(scn.GetLSCard("panno"), "Place card from hand");
        scn.LSChooseCard(scn.GetLSCard("card1"));
        scn.PassAllResponses();
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(6);
        assertEquals(2, CostToDeploy(scn, "scout1")); //test1
        scn.LSUseCardAction(scn.GetLSCard("panno"), "Place card from hand");
        scn.LSChooseCard(scn.GetLSCard("card2"));
        scn.PassAllResponses();
        scn.DSPass();
        assertEquals(1, CostToDeploy(scn, "scout2")); //test2
    }

    @Test
    public void MajorPannoDiscountCountsAgainAfterItWasUsedLastTurn() {
        var scn = DeployPhaseWith("planning");
        scn.LSUseCardAction(scn.GetLSCard("panno"), "Place card from hand");
        scn.LSChooseCard(scn.GetLSCard("card1"));
        scn.PassAllResponses();
        scn.DSPass();
        assertEquals(1, CostToDeploy(scn, "scout1"));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(6);
        scn.LSUseCardAction(scn.GetLSCard("panno"), "Place card from hand");
        scn.LSChooseCard(scn.GetLSCard("card2"));
        scn.PassAllResponses();
        scn.DSPass();
        assertEquals(1, CostToDeploy(scn, "scout2"));
    }

    @Test
    public void MajorPannoNeedsSet21StrikePlanningOnTable() {
        for (String planning : new String[]{null, "oldPlanning"}) {
            var scn = DeployPhaseWith(planning);
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("panno"), "Place card from hand"));
        }
        var scn = DeployPhaseWith("planning");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("panno"), "Place card from hand"));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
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
}
