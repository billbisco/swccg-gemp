package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("hux", "204_41");
                    put("finalizer", "204_54"); // Finalizer ([First Order] starship)
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("dantooine", "1_282"); // Dantooine
                    put("trooper", "204_40"); // First Order Stormtrooper
                    put("fn2003", "204_39"); // FN-2003 (First Order stormtrooper)
                    put("kylo", "204_43"); // Kylo Ren
                    put("storm", "1_194"); // Stormtrooper (not First Order)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GeneralHuxStatsAreCorrect() {
        /**
         * Title: General Hux
         * Side: Dark
         * Type: First Order
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: First Order, Episode Vii, Pilot, Warrior, Virtual Set 4
         * Keywords: General, Leader
         * Set: Virtual Set 4
         * Lore: Leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("hux").getBlueprint();

        assertEquals("General Hux", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Leader.", card.getLore());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.FIRST_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.FIRST_ORDER);
            add(Icon.EPISODE_VII);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void GeneralHuxAddsThreeToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("destroyer"));
        int power = scn.GetPower(scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("hux"));
        assertEquals(power + 3, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    private int Cost(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(ship));
        scn.MoveCardsToDSHand(scn.GetDSCard("hux"));
        DSReady(scn, 6);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("hux"));
        scn.DSChooseCard(scn.GetDSCard(ship));
        for (int i = 0; i < 10 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertTrue(scn.IsAboard(scn.GetDSCard(ship), scn.GetDSCard("hux")));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void GeneralHuxDeploysMinusTwoAboardFinalizer() {
        assertEquals(1, Cost("finalizer"));
        assertEquals(3, Cost("destroyer"));
    }

    @Test
    public void GeneralHuxMakesYourFirstOrderCharactersAndStarshipsDestinyPlusOne() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("hux"));
        for (String name : List.of("kylo", "trooper", "finalizer")) {
            assertEquals(scn.GetDSCard(name).getBlueprint().getDestiny() + 1, scn.GetDestiny(scn.GetDSCard(name)), scn.epsilon);
        }
        for (String name : List.of("storm", "destroyer")) {
            assertEquals(scn.GetDSCard(name).getBlueprint().getDestiny(), scn.GetDestiny(scn.GetDSCard(name)), scn.epsilon);
        }
    }

    @Test
    public void GeneralHuxTakesFirstOrderStormtrooperIntoHandOncePerGame() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("hux"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("trooper"), scn.GetDSCard("fn2003"), scn.GetDSCard("kylo"), scn.GetDSCard("storm"));
        scn.DSUseCardAction(scn.GetDSCard("hux"), "Take card into hand");
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "trooper"));
        assertTrue(DSMayChoose(scn, "fn2003"));
        assertTrue(DSOnlySees(scn, "kylo"));
        assertTrue(DSOnlySees(scn, "storm"));
        scn.DSChooseCard(scn.GetDSCard("fn2003"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("fn2003"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("hux"), "Take card into hand"));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
