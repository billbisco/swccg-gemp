package com.gempukku.swccgo.achievements.b11;

import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Shared table for the combat vehicle ladder (Ground Assault 3, Armored Column 5, Mechanized Division 7).
 * Light: Snowspeeders (3_69, non-unique T-47 combat vehicles) at Hoth: North Ridge (4th Marker) (3_62).
 * Dark: Speeder Bikes (8_169, non-unique combat vehicles) at Endor: Great Forest (8_165).
 * {@code onTable} copies are put on the table first; then (recorder attached by the test) the owner deploys one
 * more from hand.
 */
final class CombatVehicles {
    private CombatVehicles() {
    }

    static VirtualTableScenario scenario() {
        return B11Table.open(
                new HashMap<>() {{
                    put("ridge", "3_62");
                    for (int i = 1; i <= 7; i++)
                        put("snowspeeder" + i, "3_69");
                }},
                new HashMap<>() {{
                    put("forest", "8_165");
                    for (int i = 1; i <= 7; i++)
                        put("bike" + i, "8_169");
                }});
    }

    /** Puts Hoth: North Ridge and {@code onTable} of Light's Snowspeeders on the table. */
    static void lightHasSnowspeeders(VirtualTableScenario scn, int onTable) {
        var ridge = scn.GetLSCard("ridge");
        scn.MoveLocationToTable(ridge);
        for (int i = 1; i <= onTable; i++)
            scn.MoveCardsToLocation(ridge, scn.GetLSCard("snowspeeder" + i));
    }

    /** Light, with {@code onTable} Snowspeeders on the table, deploys one more: {@code onTable + 1} in all. */
    static void lightDeploysAnotherSnowspeeder(VirtualTableScenario scn, int onTable) {
        B11Table.lightDeploys(scn, scn.GetLSCard("snowspeeder" + (onTable + 1)), scn.GetLSCard("ridge"), 3);
        assertEquals(onTable + 1, combatVehicles(scn, scn.LS));
    }

    /** Puts Endor: Great Forest and {@code onTable} of Dark's Speeder Bikes on the table. */
    static void darkHasSpeederBikes(VirtualTableScenario scn, int onTable) {
        var forest = scn.GetDSCard("forest");
        scn.MoveLocationToTable(forest);
        for (int i = 1; i <= onTable; i++)
            scn.MoveCardsToLocation(forest, scn.GetDSCard("bike" + i));
    }

    /** Dark, with {@code onTable} Speeder Bikes on the table, deploys one more: {@code onTable + 1} in all. */
    static void darkDeploysAnotherSpeederBike(VirtualTableScenario scn, int onTable) {
        B11Table.darkDeploys(scn, scn.GetDSCard("bike" + (onTable + 1)), scn.GetDSCard("forest"), 3);
        assertEquals(onTable + 1, combatVehicles(scn, scn.DS));
    }

    static int combatVehicles(VirtualTableScenario scn, String player) {
        return Filters.filterActive(scn.game(), null, Filters.and(Filters.owner(player), Filters.combat_vehicle)).size();
    }
}
