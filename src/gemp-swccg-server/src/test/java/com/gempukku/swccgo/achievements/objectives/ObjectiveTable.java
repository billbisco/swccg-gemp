package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Table setup shared by the Objectives achievement tests.
 * <p>
 * It only puts cards in place: the objective on its owner's side of the table (its "Deploy ..." startup text
 * already done), and locations in the layout. Every flip still happens through the objective's own
 * "Flip this card if ..." game text, after a real game step (a phase change, a deploy, a move).
 */
final class ObjectiveTable {
    private ObjectiveTable() {
    }

    /**
     * Open format, 20 filler cards a side, the default starting sites. {@code lightObjective} / {@code darkObjective}
     * (key "objective", either may be null) start outside the deck, so the pregame does not offer them as a starting
     * objective; {@link #placeObjective} then puts one on the table.
     */
    static VirtualTableScenario scenario(HashMap<String, String> light, HashMap<String, String> dark,
                                         String lightObjective, String darkObjective) {
        return scenario(light, dark, lightObjective, darkObjective,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation);
    }

    /** As {@link #scenario(HashMap, HashMap, String, String)}, with the given starting locations. */
    static VirtualTableScenario scenario(HashMap<String, String> light, HashMap<String, String> dark,
                                         String lightObjective, String darkObjective,
                                         StartingSetup lightStart, StartingSetup darkStart) {
        return new VirtualTableScenario(light, dark, 20, 20, lightStart, darkStart,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                outside(lightObjective), outside(darkObjective), VirtualTableScenario.Open);
    }

    private static StartingSetup outside(String objective) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                var cards = new HashMap<String, String>();
                if (objective != null)
                    cards.put("objective", objective);
                return cards;
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    /** Puts the objective front side up on its owner's side of the table, its deploy text already done. */
    static void placeObjective(VirtualTableScenario scn, PhysicalCardImpl objective) {
        // Startup done first, so its "while on table" modifiers start with it.
        objective.setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(objective);
        assertFalse(objective.isFlipped());
    }

    /** Places a site (a generic one included) in the layout as part of {@code system}. */
    static void placeSite(VirtualTableScenario scn, PhysicalCardImpl site, String system) {
        var placements = scn.gameState().getLocationPlacement(scn.game(), site, system, null);
        scn.MoveLocationToTable(site, placements.getFirst());
        assertEquals(system, site.getPartOfSystem());
    }

    /** The catalog row: id, name, description, points, group and side. */
    static void assertCatalogRow(String id, String name, String description, int points, String side) {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(id)).findFirst().orElseThrow();
        assertEquals(name, row.name());
        assertEquals(description, row.description());
        assertEquals(points, row.points());
        assertEquals("Objectives", row.group());
        assertEquals(side, row.side());
    }

    static void assertFlipped(PhysicalCardImpl objective) {
        assertTrue(objective.getTitle() + " should be flipped", objective.isFlipped());
    }

    static void assertNotFlipped(PhysicalCardImpl objective) {
        assertFalse(objective.getTitle() + " should not be flipped", objective.isFlipped());
    }
}
