package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_200_134_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tibrin", "6_87"); // Tibrin
                }},
                new HashMap<>() {{
                    put("elis", "200_134"); // Elis In Hinthra
                    put("baba", "1_190"); // Ponda Baba (a smuggler)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ElisInHinthraStatsAreCorrect() {
        /**
         * Title: Elis In Hinthra
         * Side: Dark
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 4
         * Power: 4
         * Maneuver: 5
         * Hyperspeed: 4
         * Forfeit: 5
         * Icons: Starship, Reflections Ii, Independent, Pilot, Nav Computer, Scomp Link, Virtual Set 0
         * Set: Virtual Set 0
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("elis").getBlueprint();

        assertEquals("Elis In Hinthra", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.REFLECTIONS_II);
            add(Icon.INDEPENDENT);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ElisInHinthraNeedsOneForceToDeploySmugglerAboard() {
        for (int force : new int[]{0, 3}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
            scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("elis"));
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("baba"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSActivateForceCheat(3);
            scn.DrainDSForcePileTo(force);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(force, scn.GetDSForcePileCount());
            assertEquals(force == 3, scn.DSCardActionAvailable(scn.GetDSCard("elis")));
        }
    }
}
