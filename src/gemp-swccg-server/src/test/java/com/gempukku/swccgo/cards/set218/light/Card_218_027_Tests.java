package com.gempukku.swccgo.cards.set218.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_218_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("outrider", "218_27");
                    put("dash", "10_6");
                    put("leebo", "10_9");
                    put("han", "1_11");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("gesture", "13_51"); // A Useless Gesture
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void OutriderStatsAreCorrect() {
        /**
         * Title: Outrider
         * Side: Light
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 3
         * Maneuver: 3
         * Hyperspeed: 5
         * Forfeit: 5
         * Icons: Starship, Reflections Ii, Independent, Nav Computer, Scomp Link, Virtual Set 18
         * Set: Virtual Set 18
         * Lore: Highly modified Corellian Engineering Corporation YT-2400. KonGar KGDefender military grade ion engines. Griffyn/Y2TG hyperdrive. Never boarded by Imperial customs.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("outrider").getBlueprint();

        assertEquals("Outrider", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Highly modified Corellian Engineering Corporation YT-2400. KonGar KGDefender military grade ion engines. Griffyn/Y2TG hyperdrive. Never boarded by Imperial customs.", card.getLore());
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.REFLECTIONS_II);
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.MODIFIED_LIGHT_FREIGHTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Piloted(String pilot, int stacked) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("outrider"));
        if (pilot != null) scn.BoardAsPilot(scn.GetLSCard("outrider"), scn.GetLSCard(pilot));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("gesture"));
        for (int i = 1; i <= stacked; i++) scn.StackCardsOn(scn.GetDSCard("gesture"), scn.GetLSFiller(i));
        return scn;
    }

    @Test
    public void OutriderCarriesTwoPilotsAndOnePassenger() {
        var scn = Start();
        assertEquals(2, scn.GetLSCard("outrider").getBlueprint().getPilotCapacity());
        assertEquals(1, scn.GetLSCard("outrider").getBlueprint().getPassengerCapacity());
    }

    @Test
    public void OutriderIsImmuneToAttritionLessThanFourWhileDashOrLeeboPiloting() {
        for (String pilot : List.of("dash", "leebo", "han")) {
            var scn = Piloted(pilot, 0);
            assertEquals(pilot.equals("han") ? 0 : 4, AttritionImmunity(scn, scn.GetLSCard("outrider")), scn.epsilon);
        }
    }

    @Test
    public void OutriderGainsPowerManeuverAndImmunityForEachCardStackedOnAUselessGestureUpToThree() {
        int power = 0;
        for (int stacked : new int[]{0, 1, 3, 4}) {
            var scn = Piloted("dash", stacked);
            int bonus = Math.min(stacked, 3);
            if (stacked == 0) power = scn.GetPower(scn.GetLSCard("outrider"));
            assertEquals(power + bonus, scn.GetPower(scn.GetLSCard("outrider")));
            assertEquals(3 + bonus, scn.GetManeuver(scn.GetLSCard("outrider")));
            assertEquals(4 + bonus, AttritionImmunity(scn, scn.GetLSCard("outrider")), scn.epsilon);
        }
    }

    @Test
    public void OutriderDoesNotGainImmunityFromAUselessGestureWithoutAny() {
        var scn = Piloted("han", 2);
        assertEquals(0, AttritionImmunity(scn, scn.GetLSCard("outrider")), scn.epsilon);
        assertEquals(3 + 2, scn.GetManeuver(scn.GetLSCard("outrider")));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }
}
