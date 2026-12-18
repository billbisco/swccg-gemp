package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

/**
 * Seekers: Leia Seeker (2_160, Dark) "When present with Leia (or warrior) of ability < 3, choose one to be immediately
 * lost ... Seeker is also lost."; Tagge Seeker (1_160, Light), the same with Tagge (or warrior) of ability < 3.
 * Hoth: Defensive Perimeter (3rd Marker, 3_144) is next to North Ridge (4th Marker, 3_149). Each Seeker waits at the
 * Defensive Perimeter; a warrior of ability 1 walks over from North Ridge: Light's Rebel Trooper (1_28), Dark's
 * Stormtrooper (1_194).
 */
final class SeekerTable {
    private SeekerTable() {
    }

    static VirtualTableScenario table() {
        return B24Table.open(
                new HashMap<>() {{
                    put("seeker", "1_160");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("seeker", "2_160");
                    put("perimeter", "3_144");
                    put("ridge", "3_149");
                    put("stormtrooper", "1_194");
                }});
    }

    static PhysicalCardImpl perimeter(VirtualTableScenario scn) {
        return scn.GetDSCard("perimeter");
    }

    /** Both Hoth sites on table; {@code seeker} waits at the Defensive Perimeter, {@code walker} at North Ridge. */
    static void place(VirtualTableScenario scn, PhysicalCardImpl seeker, PhysicalCardImpl walker) {
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), seeker);
        scn.MoveCardsToLocation(scn.GetDSCard("ridge"), walker);
    }

    /**
     * Dark's first move phase: Dark moves {@code walker} from North Ridge to the Defensive Perimeter (1 Force). Ends when
     * the player whose turn it is orders the two cards lost at once (the walker and the Seeker).
     */
    static void darkWalksIn(VirtualTableScenario scn, PhysicalCardImpl walker) {
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(walker, scn.GetDSCard("perimeter"));
        scn.PassAllResponses();
    }

    /** Light's first move phase: Light moves {@code walker} from North Ridge to the Defensive Perimeter (1 Force). Ends as above. */
    static void lightWalksIn(VirtualTableScenario scn, PhysicalCardImpl walker) {
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSActivateForceCheat(1);
        scn.LSMoveCard(walker, scn.GetDSCard("perimeter"));
        scn.PassAllResponses();
    }
}
