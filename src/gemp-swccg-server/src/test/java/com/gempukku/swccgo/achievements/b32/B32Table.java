package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.Map;

/**
 * The table every batch b32 test starts from: default starting sites (Light: Cloud City: Chasm Walkway, Dark:
 * Tatooine: Marketplace), 20 filler cards a side, Open format. Each test names its own real cards.
 */
final class B32Table {
    private B32Table() {
    }

    static VirtualTableScenario open(Map<String, String> light, Map<String, String> dark) {
        return new VirtualTableScenario(new HashMap<>(light), new HashMap<>(dark), 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }
}
