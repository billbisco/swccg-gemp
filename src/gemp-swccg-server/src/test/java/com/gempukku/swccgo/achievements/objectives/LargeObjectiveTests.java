package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The oversized box-topper Objectives (7_297~, 7_138~, and foil) start a game and flip as the regular cards do. */
public class LargeObjectiveTests {
    private static final String[] MARKERS = {"~", "*~"};

    private static VirtualTableScenario huntDown(String id) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("camp", "1_128"); // Tatooine
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("site", "1_292"); // Tatooine: Jawa Camp
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation,
                ObjectiveTable.startup(new HashMap<>() {{
                    put("objective", id);
                    put("holotheatre", "4_161"); // Executor: Holotheatre
                    put("visage", "4_135"); // Visage Of The Emperor
                }}, scn -> {
                }),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private static void assertFaces(PhysicalCardImpl card, String bare, String markers) {
        assertEquals(bare + markers, card.getBlueprintId(true));
        assertEquals(bare + (card.isFlipped() ? "_BACK" : "") + markers, card.getBlueprintId(false));
        assertEquals("destiny", card.isFlipped() ? 7 : 0, card.getBlueprint().getDestiny(), VirtualTableScenario.epsilon);
    }

    @Test
    public void LargeHuntDownAndDestroyTheJediStartsFlipsAndFlipsBack() {
        for (String markers : MARKERS) {
            var scn = huntDown("7_297" + markers);
            scn.StartGame();
            while (!scn.AwaitingDSActivatePhaseActions()) {
                if (scn.DSDecisionAvailable("Choose"))
                    scn.DSPass();
                else
                    scn.PassAllResponses();
            }
            var objective = scn.GetDSCard("objective");
            assertInZone(Zone.LOCATIONS, scn.GetDSCard("holotheatre"));
            assertTrue(scn.IsAttachedTo(scn.GetDSCard("holotheatre"), scn.GetDSCard("visage")));
            assertInZone(Zone.SIDE_OF_TABLE, objective);
            assertFalse(objective.isFlipped());
            assertFaces(objective, "7_297", markers);

            // Vader at a battleground site and no Luke there
            scn.MoveLocationToTable(scn.GetDSCard("site"));
            scn.MoveCardsToLocation(scn.GetDSCard("site"), scn.GetDSCard("vader"));
            scn.SkipToPhase(Phase.CONTROL);
            assertTrue(objective.isFlipped());
            assertFaces(objective, "7_297", markers);

            // Luke at a battleground site turns it back
            scn.MoveCardsToLocation(scn.GetDSCard("site"), scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertFalse(objective.isFlipped());
            assertFaces(objective, "7_297", markers);
        }
    }

    @Test
    public void LargeMindWhatYouHaveLearnedStartsAndFlipsOnJediTestFive() {
        for (String markers : MARKERS) {
            var scn = new VirtualTableScenario(
                    new HashMap<>() {{
                        put("hut", "4_89"); // Dagobah: Yoda's Hut
                        put("luke", "1_19"); // Luke Skywalker
                        put("test5", "4_78"); // It Is The Future You See
                    }},
                    new HashMap<>(), 20, 20,
                    ObjectiveTable.startup(new HashMap<>() {{
                        put("objective", "7_138" + markers);
                        put("dagobah", "4_84"); // Dagobah
                    }}, s -> {
                    }),
                    StartingSetup.DefaultDSGroundLocation,
                    StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                    StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
            scn.StartGame();
            var objective = scn.GetLSCard("objective");
            assertInZone(Zone.LOCATIONS, scn.GetLSCard("dagobah"));
            assertInZone(Zone.SIDE_OF_TABLE, objective);
            assertFaces(objective, "7_138", markers);

            var hut = scn.GetLSCard("hut");
            var luke = scn.GetLSCard("luke");
            var test5 = scn.GetLSCard("test5");
            scn.MoveLocationToTable(hut);
            scn.MoveCardsToLocation(hut, luke);
            scn.AttachCardsTo(hut, test5);
            test5.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
            JediTestFive.attempt(scn);
            assertFalse(objective.isFlipped());
            JediTestFive.completeAtEndOfNextTurn(scn);

            assertTrue(objective.isFlipped());
            assertFaces(objective, "7_138", markers);
        }
    }
}
