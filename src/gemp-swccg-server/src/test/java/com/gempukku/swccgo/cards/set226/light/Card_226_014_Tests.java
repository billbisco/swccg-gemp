package com.gempukku.swccgo.cards.set226.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_226_014_Tests {
    private static final StartingSetup LS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "226_28"); // The Hidden Path
                put("order", "226_14");
                put("village", "226_21"); // Mapuzo: Mining Village
                put("safehouse", "226_22"); // Mapuzo: Safehouse
                put("corridor", "226_23"); // Mapuzo: Underground Corridor
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChoose("Left");
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("beq", "226_18"); // Kelleran Beq
                    put("kenobi", "226_24"); // Obi-Wan Kenobi, Jedi In Exile
                    put("vos", "226_26"); // Quinlan Vos
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("motti", "1_164");
                }},
                30, 30, LS_START, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void FallenOrderStatsAreCorrect() {
        /**
         * Title: Fallen Order
         * Side: Light
         * Type: Epic Event
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Epic Event, Virtual Set 26
         * Set: Virtual Set 26
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("order").getBlueprint();

        assertEquals("Fallen Order", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void FallenOrderStacksThreeJediSurvivorsWhenDeployed() {
        var scn = Start();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("order"));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("order"), scn.GetLSCard("beq")));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("order"), scn.GetLSCard("kenobi")));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("order"), scn.GetLSCard("vos")));
        assertEquals(3, scn.GetStackedCards(scn.GetLSCard("order")).size());
    }

    @Test
    public void FallenOrderRequiresTheHiddenPathOnTable() {
        //test1: playable from hand with The Hidden Path on table; test2: not without it
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("order"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("order"))); //test1
        scn.MoveOutOfPlay(scn.GetLSCard("objective"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("order"))); //test2
    }

    @Test
    public void FallenOrderDeploysStackedJediSurvivorsToSafehouseForThree() {
        //test1: only during your deploy phase
        //test2: only to Safehouse
        //test3: for 3 Force; and a second one the same phase
        var scn = Start();
        var order = scn.GetLSCard("order");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(6);
        assertFalse(scn.LSCardActionAvailable(order, "Deploy a Jedi Survivor")); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(order, "Deploy a Jedi Survivor");
        scn.LSChooseCard(scn.GetLSCard("beq"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("safehouse"), scn.GetLSCard("beq")); //test2
        assertEquals(force - 3, scn.GetLSForcePileCount()); //test3
        scn.LSDecided("0");
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(order, "Deploy a Jedi Survivor"));
    }

    @Test
    public void FallenOrderResetsJediSurvivorsOnlyWhileTheHiddenPathIsOnTable() {
        //test1: power, forfeit and deploy cost are 3 and the game text is canceled
        //test2: other characters are unchanged
        //test3: all restored without The Hidden Path
        var scn = Start();
        var beq = scn.GetLSCard("beq");
        scn.MoveCardsToLocation(scn.GetLSCard("safehouse"), beq, scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(3, scn.GetPower(beq)); //test1
        assertEquals(3, scn.GetForfeit(beq));
        assertEquals(3, scn.GetDeployCost(scn.GetLSCard("vos")));
        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), beq));
        assertEquals(3, scn.GetPower(scn.GetLSCard("han"))); //test2
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("han")));
        scn.MoveOutOfPlay(scn.GetLSCard("objective"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(6, scn.GetPower(beq)); //test3
        assertEquals(8, scn.GetForfeit(beq));
        assertEquals(8, scn.GetDeployCost(scn.GetLSCard("vos")));
        assertFalse(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), beq));
    }

    @Test
    public void FallenOrderJediSurvivorsMoveUsingLandspeedForFree() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("safehouse"), scn.GetLSCard("beq"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        var next = scn.IsAdjacentTo(scn.GetLSCard("safehouse"), scn.GetLSCard("corridor")) ? scn.GetLSCard("corridor") : scn.GetLSCard("village");
        scn.LSMoveCard(scn.GetLSCard("beq"), next);
        scn.PassAllResponses();
        assertAtLocation(next, scn.GetLSCard("beq"));
        assertEquals(force, scn.GetLSForcePileCount());
        scn.DSPass();
        scn.LSMoveCard(scn.GetLSCard("han"), next);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    private VirtualTableScenario Forfeit(String lost) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("safehouse"), scn.GetLSCard(lost), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetDSCard("motti"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("safehouse"));
        for (int i = 0; i < 60 && !scn.AwaitingLSBattleDamagePayment(); i++) Step(scn);
        scn.LSChooseCard(scn.GetLSCard(lost));
        return scn;
    }

    @Test
    public void FallenOrderStacksJustLostJediSurvivorForOneForce() {
        var scn = Forfeit("beq");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("order"), "Stack");
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("order"), "Stack");
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("order"), scn.GetLSCard("beq")));
        assertInZone(Zone.STACKED, scn.GetLSCard("beq"));
        assertEquals(lost, scn.GetLSLostPileCount());
    }

    @Test
    public void FallenOrderStackingIsOptionalAndForJediSurvivorsOnly() {
        for (String lost : new String[]{"beq", "luke"}) {
            var scn = Forfeit(lost);
            boolean offered = false;
            for (int i = 0; i < 40 && scn.IsActiveBattle(); i++) {
                offered |= Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("order"), "Stack");
                Step(scn);
            }
            assertEquals(lost.equals("beq"), offered);
            assertInZone(Zone.LOST_PILE, scn.GetLSCard(lost));
        }
    }

    @Test
    public void FallenOrderMakesJediSurvivorsImmuneToColdFeet() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("safehouse"), scn.GetLSCard("beq"), scn.GetLSCard("han"));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("beq"), Title.Cold_Feet));
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("han"), Title.Cold_Feet));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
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
