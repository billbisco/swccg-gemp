package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * The table most batch b27 tests start from: default starting sites (Light: Cloud City: Chasm Walkway, Dark:
 * Tatooine: Marketplace), 20 filler cards a side, Open format. Each test names its own real cards.
 */
final class B27Table {
    private B27Table() {
    }

    static VirtualTableScenario open(HashMap<String, String> light, HashMap<String, String> dark) {
        return new VirtualTableScenario(light, dark, 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Checks the catalog row: name, description, points, group and side. */
    static void assertRow(String id, String name, String description, int points, String group, String side) {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(id)).findFirst().orElseThrow();
        assertEquals(name, row.name());
        assertEquals(description, row.description());
        assertEquals(points, row.points());
        assertEquals(group, row.group());
        assertEquals(side, row.side());
    }
}
