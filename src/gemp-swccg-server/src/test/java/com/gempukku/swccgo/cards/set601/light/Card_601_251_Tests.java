package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_251_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_251");
                    put("leader", "1_29"); // Red Leader
                    put("luke", "1_19"); // Luke Skywalker (a pilot, no Red Leader)
                    put("red3", "1_145"); // Red 3 (unique Red Squadron X-wing)
                    put("red5", "2_71"); // Red 5
                    put("xwing", "1_146"); // X-wing (not unique)
                    put("gold", "1_141"); // Gold 1 (no Red Squadron)
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void Red1StatsAreCorrect() {
        /**
         * Title: Red 1
         * Side: Light
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 3
         * Maneuver: 4
         * Hyperspeed: 5
         * Forfeit: 5
         * Icons: Starship, Nav Computer, Scomp Link, Legacy Block 6
         * Keywords: Red Squadron
         * Persona: Red 1
         * Set: Legacy
         * Lore: Lead fighter of Red Squadron at Battle of Yavin. Flown by Garven Dreis. Also served at main Rebel base on Dantooine.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Red 1", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Lead fighter of Red Squadron at Battle of Yavin. Flown by Garven Dreis. Also served at main Rebel base on Dantooine.", card.getLore());
        assertTrue(card.hasPersona(Persona.RED_1));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void Red1MayAddOnlyRedLeaderAsPilot() {
        for (String pilot : List.of("leader", "luke")) {
            var scn = Table();
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("red3"));
            scn.MoveCardsToLSHand(scn.GetLSCard(pilot));
            LSReady(scn, 8);
            scn.LSDeployCard(scn.GetLSCard(pilot));
            assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("red3")));
            assertEquals(pilot.equals("leader"), scn.LSHasCardChoiceAvailable(scn.GetLSCard("card")));
        }
    }

    private VirtualTableScenario Piloted() {
        var scn = Table();
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("leader"));
        return scn;
    }

    @Test
    public void Red1MakesXWingsImmuneToTallonRoll() {
        //test1: every X-wing on table, itself included; test2: no other starfighter; test3: only to that card
        var scn = Piloted();
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"), scn.GetLSCard("gold"));
        assertTrue(ImmuneTo(scn, scn.GetLSCard("card"), Title.Tallon_Roll)); //test1
        assertTrue(ImmuneTo(scn, scn.GetLSCard("xwing"), Title.Tallon_Roll));
        assertFalse(ImmuneTo(scn, scn.GetLSCard("gold"), Title.Tallon_Roll)); //test2
        assertFalse(ImmuneTo(scn, scn.GetLSCard("xwing"), Title.Alter)); //test3
    }

    @Test
    public void Red1TakesUniqueRedSquadronXWingExceptRedFiveIntoHandForOneForceOncePerTurn() {
        //test1: Red 3, not Red 5, a non-unique X-wing or another starfighter; test2: 1 Force; test3: once per turn; test4: again next turn
        var scn = Piloted();
        LSReady(scn, 4);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("red3"), scn.GetLSCard("red5"), scn.GetLSCard("xwing"), scn.GetLSCard("gold"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Reserve Deck");
        for (int i = 0; i < 10 && !LSMayChoose(scn, "red3"); i++) Step(scn);
        assertTrue(LSOnlySees(scn, "red5")); //test1
        assertTrue(LSOnlySees(scn, "xwing"));
        assertTrue(LSOnlySees(scn, "gold"));
        scn.LSChooseCard(scn.GetLSCard("red3"));
        Settle(scn);
        assertInHand(scn.GetLSCard("red3"));
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
        scn.DSPass();
        assertTrue(scn.LSDecisionAvailable("Deploy action"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Reserve Deck")); //test3
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Reserve Deck")); //test4
    }

    @Test
    public void Red1TakesNoXWingWithoutForceToUse() {
        for (int force : new int[]{0, 1}) {
            var scn = Piloted();
            scn.SkipToLSTurn(Phase.CONTROL);
            if (scn.GetLSForcePileCount() > force) scn.LSUseForceCheat(scn.GetLSForcePileCount() - force);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(force, scn.GetLSForcePileCount());
            assertEquals(force == 1, scn.LSCardActionAvailable(scn.GetLSCard("card"), "Reserve Deck"));
        }
    }

    @Test
    public void Red1IsImmuneToAttritionLessThanFive() {
        var scn = Piloted();
        assertEquals(5, Immunity(scn, scn.GetLSCard("card")), scn.epsilon);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }
}
