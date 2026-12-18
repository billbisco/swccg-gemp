package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

/**
 * Dark's probe droids around Hoth.
 * <ul>
 *   <li>Probe Droid (3_90, not unique): "Deploys only if a Star Destroyer on table. Once during each of your control
 *   phases, may peek at X cards randomly selected from opponent's hand, where X = number of [Light Side Force] icons
 *   at same site."</li>
 *   <li>Probe Antennae (3_97): "Use 1 Force to deploy on one of your other droids. When at a site you control, once
 *   during each of your control phases, you may peek at one card randomly selected from opponent's hand." Here on
 *   R4-M9, a droid that is not a probe droid.</li>
 *   <li>That's It, The Rebels Are There! (3_137): "If you have a probe droid at a site during your control phase, move
 *   one of your starships to the related system."</li>
 * </ul>
 * Table: Hoth (parsec 5) with Hoth: Defensive Perimeter (one [Light Side Force] icon) and Hoth: Ice Plains (none),
 * Kessel (parsec 8). Stalker, an
 * Imperial-class Star Destroyer (hyperspeed 4), is at Kessel.
 */
final class ProbeDroids {
    private ProbeDroids() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("hoth", "3_143"); // Hoth (system)
                    put("perimeter", "3_144"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("plains", "3_148"); // Hoth: Ice Plains (5th Marker): no [Light Side Force] icon
                    put("kessel", "1_288"); // Kessel (system)
                    put("stalker", "3_152"); // Stalker
                    put("probe1", "3_90"); // Probe Droid
                    put("probe2", "3_90"); // Probe Droid
                    put("probe3", "3_90"); // Probe Droid
                    put("antennae", "3_97"); // Probe Antennae
                    put("r4", "1_193"); // R4-M9
                    put("thatsIt", "3_137"); // That's It, The Rebels Are There!
                }},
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
    }

    /** Hoth, its Defensive Perimeter and Ice Plains and Kessel on table; Stalker at Kessel; 3 Rebel Troopers in Light's hand. */
    static void setUp(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        var kessel = scn.GetDSCard("kessel");
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, scn.GetDSCard("stalker"));
        scn.MoveCardsToLSHand(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
    }
}
