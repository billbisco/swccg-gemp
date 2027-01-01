package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_210_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blue1", "210_5");
                    put("snap", "208_11"); // Temmin "Snap" Wexley
                    put("biggs", "1_3"); // Biggs Darklighter
                    put("yavin", "1_135"); // Yavin 4 (parsec 4)
                    put("hoth", "3_55"); // Hoth (parsec 5, your system)
                }},
                new HashMap<>() {{
                    put("dantooine", "1_282"); // Dantooine (parsec 5)
                    put("tatooine", "1_289"); // Tatooine (parsec 7)
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BlueSquadron1StatsAreCorrect() {
        /**
         * Title: Blue Squadron 1
         * Side: Light
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Maneuver: 5
         * Hyperspeed: 5
         * Forfeit: 5
         * Icons: Starship, Resistance, Nav Computer, Scomp Link, Episode Vii, Virtual Set 10
         * Keywords: Blue Squadron
         * Persona: Blue Squadron 1
         * Set: Virtual Set 10
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("blue1").getBlueprint();

        assertEquals("Blue Squadron 1", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.BLUE_SQUADRON_1));
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.RESISTANCE);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLUE_SQUADRON);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario InSpace() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        return scn;
    }

    @Test
    public void BlueSquadron1MayAddOnePilot() {
        var scn = InSpace();
        assertEquals(1, scn.GetLSCard("blue1").getBlueprint().getPilotCapacity());
        assertEquals(0, scn.GetLSCard("blue1").getBlueprint().getPassengerCapacity());
    }

    private int CostAboard(String pilot) {
        var scn = InSpace();
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("blue1"));
        scn.MoveCardsToLSHand(scn.GetLSCard(pilot));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(pilot));
        scn.LSChooseCard(scn.GetLSCard("blue1"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("blue1"), scn.GetLSCard(pilot)));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void BlueSquadron1LetsSnapDeployFreeAboard() {
        assertEquals(0, CostAboard("snap"));
        assertEquals(2, CostAboard("biggs"));
    }

    @Test
    public void BlueSquadron1IsImmuneToAttritionLessThanFiveOnlyWhileSnapPiloting() {
        for (String pilot : List.of("snap", "biggs")) {
            var scn = InSpace();
            scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("blue1"));
            scn.BoardAsPilot(scn.GetLSCard("blue1"), scn.GetLSCard(pilot));
            assertEquals(pilot.equals("snap") ? 5 : 0, AttritionImmunity(scn, scn.GetLSCard("blue1")), scn.epsilon);
        }
    }

    private VirtualTableScenario OpponentDrains(String pilot, PhysicalCardImpl system, VirtualTableScenario scn, int force) {
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("blue1"));
        scn.BoardAsPilot(scn.GetLSCard("blue1"), scn.GetLSCard(pilot));
        scn.MoveCardsToLocation(system, scn.GetDSCard("destroyer"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.DSForceDrainAt(system);
        for (int i = 0; i < 12 && scn.IsActiveForceDrain() && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("blue1"), "Cancel Force drain") && !scn.AwaitingLSForceLossPayment(); i++) Step(scn);
        return scn;
    }

    @Test
    public void BlueSquadron1WithSnapUsesOneForceToCancelForceDrainAtOpponentsSystemWithinOneParsec() {
        var scn = InSpace();
        OpponentDrains("snap", scn.GetDSCard("dantooine"), scn, 2);
        scn.LSUseCardAction(scn.GetLSCard("blue1"), "Cancel Force drain");
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSForcePileCount());
        assertEquals(0, scn.GetLSLostPileCount());
        assertFalse(scn.IsActiveForceDrain());
    }

    @Test
    public void BlueSquadron1NeedsOneForceToCancelForceDrain() {
        var scn = InSpace();
        OpponentDrains("snap", scn.GetDSCard("dantooine"), scn, 0);
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void BlueSquadron1DoesNotCancelForceDrainFartherAwayOrAtYourSystemOrWithoutSnap() {
        //test1: three parsecs away; test2: your own system; test3: another pilot
        var scn = InSpace();
        assertTrue(OpponentDrains("snap", scn.GetDSCard("tatooine"), scn, 2).AwaitingLSForceLossPayment()); //test1
        scn = InSpace();
        assertTrue(OpponentDrains("snap", scn.GetLSCard("hoth"), scn, 2).AwaitingLSForceLossPayment()); //test2
        scn = InSpace();
        assertTrue(OpponentDrains("biggs", scn.GetDSCard("dantooine"), scn, 2).AwaitingLSForceLossPayment()); //test3
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
}
