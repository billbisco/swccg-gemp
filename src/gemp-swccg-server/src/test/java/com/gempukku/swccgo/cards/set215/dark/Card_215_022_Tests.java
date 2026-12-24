package com.gempukku.swccgo.cards.set215.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_215_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("claw", "4_11"); // Landing Claw
                }},
                new HashMap<>() {{
                    put("piett", "215_22");
                    put("executor", "15_309"); // Star Destroyer Executor
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("station", "4_160"); // Executor: Control Station
                    put("comm", "4_159"); // Executor: Comm Station
                    put("tatooine", "1_289"); // Tatooine
                    put("orders", "215_25"); // Emperor's Orders
                    put("other", "1_314");
                    put("pilot", "1_172");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AdmiralPiettStatsAreCorrect() {
        /**
         * Title: Admiral Piett
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 3
         * Ability: 3
         * Forfeit: 6
         * Icons: Imperial, Death Star Ii, Pilot, Warrior, Virtual Set 15
         * Keywords: Admiral, Leader
         * Persona: Piett
         * Set: Virtual Set 15
         * Lore: Veteran of the Imperial military machine. Leader of the Imperial fleet at Endor. Skilled at political maneuvering and appeasing his powerful superiors.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("piett").getBlueprint();

        assertEquals("Admiral Piett", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Veteran of the Imperial military machine. Leader of the Imperial fleet at Endor. Skilled at political maneuvering and appeasing his powerful superiors.", card.getLore());
        assertTrue(card.hasPersona(Persona.PIETT));
        assertEquals(ExpansionSet.SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_15);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Aboard(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard(ship));
        scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("piett"));
        return scn;
    }

    @Test
    public void AdmiralPiettAddsThreeToPowerOfExecutorOnly() {
        var scn = Aboard("executor");
        assertEquals(scn.GetDSCard("executor").getBlueprint().getPower() + 3, scn.GetPower(scn.GetDSCard("executor")), scn.epsilon);
        scn = Aboard("destroyer");
        assertEquals(scn.GetDSCard("destroyer").getBlueprint().getPower(), scn.GetPower(scn.GetDSCard("destroyer")), scn.epsilon);
    }

    @Test
    public void AdmiralPiettDeploysMinusOneForEachOfYourStarshipSites() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("piett"));
        assertEquals(4, scn.GetDeployCost(scn.GetDSCard("piett")));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("executor"));
        assertEquals(4, scn.GetDeployCost(scn.GetDSCard("piett")));
        scn.MoveLocationToTable(scn.GetDSCard("station"));
        assertEquals(3, scn.GetDeployCost(scn.GetDSCard("piett")));
        scn.MoveLocationToTable(scn.GetDSCard("comm"));
        assertEquals(2, scn.GetDeployCost(scn.GetDSCard("piett")));
    }

    @Test
    public void AdmiralPiettPilotingExecutorTakesEmperorsOrdersIntoHandOncePerGame() {
        var scn = Aboard("executor");
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("orders"), scn.GetDSCard("other"));
        scn.DSUseCardAction(scn.GetDSCard("piett"), "Take Emperor's Orders");
        assertTrue(DSMayChoose(scn, "orders"));
        assertTrue(DSOnlySees(scn, "other"));
        scn.DSChooseCard(scn.GetDSCard("orders"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("orders"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("piett"), "Take Emperor's Orders"));
        scn = Aboard("destroyer");
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("piett"), "Take Emperor's Orders"));
    }

    @Test
    public void AdmiralPiettStopsStarfightersHereAttaching() {
        for (boolean piett : new boolean[]{true, false}) {
            var scn = Aboard("executor");
            if (!piett) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("piett"));
            scn.BoardAsPilot(scn.GetDSCard("executor"), scn.GetDSCard("pilot"));
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("xwing"));
            scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("claw"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(!piett, scn.LSCardActionAvailable(scn.GetLSCard("claw")));
        }
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }
}
