package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_217_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("speeder1", "3_69"); // Snowspeeder
                    put("speeder2", "3_69");
                    put("landspeeder", "1_149"); // Luke's X-34 Landspeeder
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("ridge", "217_12");
                    put("plains", "3_148"); // Hoth: Ice Plains (5th Marker)
                    put("blizzard", "3_155"); // Blizzard 2
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HothNorthRidgeStatsAreCorrect() {
        /**
         * Title: Hoth: North Ridge (4th Marker)
         * Side: Dark
         * Type: Location
         * Subtype: Site
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Dark Force x2, Light Force, Hoth, Exterior Site, Planet, Virtual Set 17
         * Keywords: Marker 4
         * Set: Virtual Set 17
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("ridge").getBlueprint();
        assertEquals("Hoth: North Ridge (4th Marker)", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.HOTH);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MARKER_4);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        return scn;
    }

    private int CostToMove(String card, String from, String to) {
        var scn = Start();
        var a = from.equals("perimeter") ? scn.GetLSCard(from) : scn.GetDSCard(from);
        var b = to.equals("perimeter") ? scn.GetLSCard(to) : scn.GetDSCard(to);
        assertTrue(scn.IsAdjacentTo(a, b));
        scn.MoveCardsToLocation(a, scn.GetDSCard(card));
        scn.SkipToPhase(Phase.MOVE);
        int before = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard(card), b);
        scn.PassAllResponses();
        assertAtLocation(b, scn.GetDSCard(card));
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void HothNorthRidgeATATsMoveToAndFromHereForFree() {
        assertEquals(0, CostToMove("blizzard", "ridge", "plains"));
        assertEquals(0, CostToMove("blizzard", "plains", "ridge"));
        assertEquals(1, CostToMove("st1", "ridge", "plains"));
    }

    @Test
    public void HothNorthRidgeATATsMayNotDeployHereDuringYourFirstTurn() {
        //test1: not in the first turn, but to another site; test2: other vehicles or characters may; test3: in the second turn
        for (int turn = 1; turn <= 2; turn++) {
            var scn = Start();
            scn.MoveCardsToDSHand(scn.GetDSCard("blizzard"), scn.GetDSCard("st1"));
            if (turn == 2) StepTo(scn, VirtualTableScenario.LS, Phase.DRAW);
            for (int i = 0; i < 30 && !scn.GetCurrentPlayer().equals(VirtualTableScenario.DS); i++) Step(scn);
            scn.DSActivateForceCheat(6);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSDeployCard(scn.GetDSCard("blizzard"));
            assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("plains"))); //test1
            assertEquals(turn == 2, scn.DSHasCardChoiceAvailable(scn.GetDSCard("ridge"))); //test3
        }
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("st1"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("ridge"))); //test2
    }

    @Test
    public void HothNorthRidgeT47sArePowerPlusOneHere() {
        var scn = Start();
        var ridge = scn.GetDSCard("ridge");
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetLSCard("speeder1"), scn.GetLSCard("landspeeder"));
        int speeder = scn.GetPower(scn.GetLSCard("speeder1"));
        int landspeeder = scn.GetPower(scn.GetLSCard("landspeeder"));
        scn.MoveCardsToLocation(ridge, scn.GetLSCard("speeder1"), scn.GetLSCard("landspeeder"));
        assertEquals(speeder + 1, scn.GetPower(scn.GetLSCard("speeder1")));
        assertEquals(landspeeder, scn.GetPower(scn.GetLSCard("landspeeder")));
    }

    private int LightDrain(String... cards) {
        var scn = Start();
        var ridge = scn.GetDSCard("ridge");
        for (String card : cards) scn.MoveCardsToLocation(ridge, scn.GetLSCard(card));
        scn.SkipToLSTurn(Phase.CONTROL);
        return LSDrain(scn, ridge);
    }

    @Test
    public void HothNorthRidgeAddsOneToForceDrainWithTwoPilotedT47s() {
        assertEquals(3, LightDrain("speeder1", "speeder2"));
        assertEquals(2, LightDrain("speeder1", "trooper"));
    }

    private int LSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.LSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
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
}
