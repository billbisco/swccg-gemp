package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_097_Tests {
    /** The objectives are not played at the start of the game. */
    private static StartingSetup OutsideDeck(String name, String id) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put(name, id);
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bravo", "14_56"); // Bravo 4 (adds 1 to your Force drains at Naboo)
                    put("pilot", "1_27"); // Rebel Pilot
                    put("tantive", "201_19"); // Tantive IV (adds one Light Side Force icon here)
                    put("naboo", "12_78"); // Naboo
                }},
                new HashMap<>() {{
                    put("victory", "601_97");
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                OutsideDeck("objective", "10_26"), OutsideDeck("ownObjective", "10_29"), // Watch Your Step and Agents Of Black Sun ([Reflections II])
                VirtualTableScenario.Open);
    }

    @Test
    public void VictoryStatsAreCorrect() {
        /**
         * Title: Victory
         * Side: Dark
         * Type: Starship
         * Subtype: CAPITAL
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 6
         * Power: 5
         * Armor: 5
         * Hyperspeed: 4
         * Forfeit: 6
         * Icons: Starship, A New Hope, Pilot, Nav Computer, Scomp Link, Legacy Block 7
         * Keywords: Ship Docking Capability
         * Set: Legacy (Virtual Block 7)
         * Lore: Commissioned by the Old Republic at end of the Clone Wars, Rendili StarDrive's Victory-class starship is atmosphere-capable but has a low sublight speed.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("victory").getBlueprint();

        assertEquals("Victory", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Commissioned by the Old Republic at end of the Clone Wars, Rendili StarDrive's Victory-class starship is atmosphere-capable but has a low sublight speed.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.A_NEW_HOPE);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.VICTORY_CLASS_STAR_DESTROYER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table(boolean victory) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveLocationToTable(scn.GetLSCard("naboo"));
        if (victory) scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("victory"));
        return scn;
    }

    @Test
    public void VictoryCarriesFourPilotsAndSixPassengersAndPermanentPilotProvidesAbilityOfFour() {
        var scn = Table(true);
        var card = scn.GetDSCard("victory").getBlueprint();
        assertEquals(4, card.getPilotCapacity());
        assertEquals(6, card.getPassengerCapacity());
        assertEquals(4, scn.GetDSAbilityAtLocation(scn.GetDSCard("dantooine")));
    }

    @Test
    public void VictoryStopsStarshipsOfOpponentAddingLightSideIcons() {
        for (boolean victory : new boolean[]{true, false}) {
            var scn = Table(victory);
            int icons = scn.GetIconCount(scn.GetLSCard("naboo"), Icon.LIGHT_FORCE);
            scn.MoveCardsToLocation(scn.GetLSCard("naboo"), scn.GetLSCard("tantive"));
            assertEquals(victory ? icons : icons + 1, scn.GetIconCount(scn.GetLSCard("naboo"), Icon.LIGHT_FORCE));
        }
    }

    private float DrainAtNaboo(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("naboo"), VirtualTableScenario.LS);
    }

    @Test
    public void VictoryStopsStarshipsOfOpponentAddingToForceDrains() {
        for (boolean victory : new boolean[]{true, false}) {
            var scn = Table(victory);
            float drain = DrainAtNaboo(scn);
            scn.MoveCardsToLocation(scn.GetLSCard("naboo"), scn.GetLSCard("bravo"));
            scn.BoardAsPilot(scn.GetLSCard("bravo"), scn.GetLSCard("pilot"));
            assertEquals(victory ? drain : drain + 1, DrainAtNaboo(scn), scn.epsilon);
        }
    }

    @Test
    public void VictoryIsImmuneToAttritionOnlyWhileReflectionsIIObjectiveOfOpponentOnTable() {
        //test1: none; test2: your own; test3: the opponent's
        var scn = Table(true);
        assertFalse(scn.IsImmuneToAttrition(scn.GetDSCard("victory"))); //test1
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("ownObjective"));
        assertFalse(scn.IsImmuneToAttrition(scn.GetDSCard("victory"))); //test2
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("objective"));
        assertTrue(scn.IsImmuneToAttrition(scn.GetDSCard("victory"))); //test3
    }
}
