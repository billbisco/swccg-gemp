package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Collapsing Corridor (3_118). Hoth: Defensive Perimeter (3rd marker) and Hoth: Snow Trench (2nd marker) are on the
 * table with no 1st marker, so the Snow Trench is the innermost marker. Dark's Blizzard 2 (AT-AT, permanent pilot)
 * moves there from the Defensive Perimeter; Dark then plays Collapsing Corridor at an underground Hoth site, either
 * Light's Hoth: Echo Corridor or Dark's own Hoth: Echo Command Center (War Room). Destiny more than 2 (the marker number) collapses it.
 */
final class CollapsingCorridorHarness {
    private CollapsingCorridorHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("trench", "3_063", "corridor", "3_058")),
                new HashMap<>(Map.of("perimeter", "3_144", "commandcenter", "3_145", "blizzard2", "3_155",
                        "collapsing", "3_118")),
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        scn.MoveLocationToTable(scn.GetDSCard("commandcenter"));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("blizzard2"));
        scn.MoveCardsToHand(scn.GetDSCard("collapsing"));
        return scn;
    }

    /**
     * Dark moves Blizzard 2 to the Snow Trench (the innermost marker), then plays Collapsing Corridor at
     * {@code site}, drawing {@code destiny}. The test then checks whether the site is collapsed.
     */
    static void moveAndCollapse(VirtualTableScenario scn, PhysicalCardImpl site, int destiny) {
        var blizzard = scn.GetDSCard("blizzard2");
        var trench = scn.GetLSCard("trench");
        var collapsing = scn.GetDSCard("collapsing");
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSActivateForceCheat(4);
        scn.PrepareDSDestiny(destiny);
        scn.DSMoveCard(blizzard, trench);
        // Responses to the 1 Force cost, to "moving" and to "moved": Light answers first each time.
        scn.LSExpectDecision("Use 1 Force - Optional responses");
        scn.LSPass();
        scn.DSPass();
        scn.LSExpectDecision("MOVING_USING_LANDSPEED - Optional responses");
        scn.LSPass();
        scn.DSPass();
        scn.LSExpectDecision("MOVED_USING_LANDSPEED - Optional responses");
        scn.LSPass();
        assertEquals(trench, blizzard.getAtLocation());
        // Blizzard 2 just moved to the innermost marker: Collapsing Corridor is now playable.
        scn.DSPlayCard(collapsing);
        scn.DSExpectDecision("Choose underground site");
        scn.DSChooseCard(site);
        scn.PassAllResponses();
    }
}
