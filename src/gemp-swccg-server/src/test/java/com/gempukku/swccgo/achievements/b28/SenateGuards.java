package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

/**
 * Coruscant: Galactic Senate (Dark, 12_167) with Coruscant Guards (Coruscant, 12_3 Light / 12_100 Dark: "Once per turn,
 * may use 1 Force to add 2 to politics of one of your senators present for remainder of turn.") and one senator a side:
 * Tendau Bendon (12_32, Light) and Aks Moe (12_97, Dark). Coruscant Guards have no politics.
 */
final class SenateGuards {
    private SenateGuards() {
    }

    /** The player holding the senate majority now, or null. */
    static String majority(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getPlayerWithSenateMajority(scn.game().getGameState());
    }

    /** The politics of {@code senator} now. */
    static int politics(VirtualTableScenario scn, PhysicalCardImpl senator) {
        return Math.round(scn.game().getModifiersQuerying().getPolitics(scn.game().getGameState(), senator));
    }

    static VirtualTableScenario table() {
        return B28Table.open(
                new HashMap<>() {{
                    put("guard1", "12_3");
                    put("guard2", "12_3");
                    put("senator", "12_32");    // Tendau Bendon
                }},
                new HashMap<>() {{
                    put("senate", "12_167");
                    put("guard1", "12_100");
                    put("guard2", "12_100");
                    put("senator", "12_97");    // Aks Moe
                }});
    }
}
