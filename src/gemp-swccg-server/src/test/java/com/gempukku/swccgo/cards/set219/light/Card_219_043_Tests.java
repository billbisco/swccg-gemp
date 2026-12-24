package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ops", "219_43");
                    put("lothal", "219_38"); // Lothal
                    put("temple", "219_41"); // Lothal: Jedi Temple
                    put("town", "219_42"); // Lothal: Tarkintown
                    put("malachor", "219_36"); // Malachor
                    put("mandalore", "219_37"); // Mandalore
                    put("chopper", "208_2"); // C1-10P (Chopper)
                    put("wedge", "2_23"); // Wedge Antilles
                    put("zeb", "208_13"); // Zeb Orrelios
                    put("sabine", "207_9"); // Sabine Wren
                    put("luke", "1_19");
                    put("awing", "9_62"); // A-wing
                    put("xwing", "1_146");
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("alter", "12_145"); // Alter
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PhoenixSquadronOperationsStatsAreCorrect() {
        /**
         * Title: Phoenix Squadron Operations
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Virtual Set 19
         * Set: Virtual Set 19
         * Lore: The heroes of the Rebellion know that where there is life, there is hope.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("ops").getBlueprint();

        assertEquals("Phoenix Squadron Operations", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("The heroes of the Rebellion know that where there is life, there is hope.", card.getLore());
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Deploy(boolean lothal, boolean effect, String... hand) {
        var scn = Start();
        if (lothal) scn.MoveLocationToTable(scn.GetLSCard("lothal"));
        scn.MoveLocationToTable(scn.GetLSCard("temple"));
        scn.MoveLocationToTable(scn.GetLSCard("town"));
        if (effect) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ops"));
        for (String name : hand) scn.MoveCardsToLSHand(scn.GetLSCard(name));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void PhoenixSquadronOperationsDeploysOnlyIfLothalOnTable() {
        var scn = Deploy(true, false, "ops");
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("ops")));
        scn = Deploy(false, false, "ops");
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("ops")));
    }

    private int Cost(boolean effect, String card) {
        var scn = Deploy(true, effect, card);
        return LSPays(scn, card, scn.GetLSCard("temple"));
    }

    @Test
    public void PhoenixSquadronOperationsMakesChopperSabineAndZebDeployMinusOne() {
        for (String name : List.of("chopper", "sabine", "zeb")) assertEquals(Cost(false, name) - 1, Cost(true, name));
        for (String name : List.of("wedge", "luke")) assertEquals(Cost(false, name), Cost(true, name));
    }

    @Test
    public void PhoenixSquadronOperationsDeploysSystemOrPhoenixCardFromReserveDeckOncePerTurn() {
        //test1: the three systems, Chopper, Wedge, Zeb and an A-wing; test2: nothing else; test3: once per turn
        var scn = Deploy(true, true);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("malachor"), scn.GetLSCard("mandalore"), scn.GetLSCard("chopper"), scn.GetLSCard("wedge"), scn.GetLSCard("zeb"), scn.GetLSCard("awing"), scn.GetLSCard("sabine"), scn.GetLSCard("luke"), scn.GetLSCard("xwing"), scn.GetLSCard("tatooine"));
        scn.LSUseCardAction(scn.GetLSCard("ops"), "Deploy");
        scn.PassAllResponses();
        for (String name : List.of("malachor", "mandalore", "chopper", "wedge", "zeb", "awing")) assertTrue(LSMayChoose(scn, name)); //test1
        for (String name : List.of("sabine", "luke", "xwing", "tatooine")) assertTrue(LSOnlySees(scn, name)); //test2
        scn.LSChooseCard(scn.GetLSCard("mandalore"));
        for (int i = 0; i < 10 && !scn.AwaitingDSDeployPhaseActions(); i++) Step(scn);
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("mandalore"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("ops"), "Deploy")); //test3
    }

    @Test
    public void PhoenixSquadronOperationsDeploysCharacterFromReserveDeckToLothalLocationsOnly() {
        var scn = Deploy(true, true);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("zeb"));
        scn.LSUseCardAction(scn.GetLSCard("ops"), "Deploy");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("zeb"));
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("temple"), scn.GetLSCard("town")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("temple"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("temple"), scn.GetLSCard("zeb"));
    }

    @Test
    public void PhoenixSquadronOperationsIsImmuneToAlter() {
        var scn = Deploy(true, true);
        assertTrue(ImmuneTo(scn, scn.GetLSCard("ops"), Title.Alter));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private int LSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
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
}
