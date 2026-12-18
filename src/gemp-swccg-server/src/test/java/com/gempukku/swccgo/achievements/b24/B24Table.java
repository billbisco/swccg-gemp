package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

/**
 * The table most batch b24 tests start from: default starting sites (Light: Cloud City: Chasm Walkway, Dark:
 * Tatooine: Marketplace), 20 filler cards a side, Open format. Each test names its own real cards.
 */
final class B24Table {
    private B24Table() {
    }

    static VirtualTableScenario open(HashMap<String, String> light, HashMap<String, String> dark) {
        return new VirtualTableScenario(light, dark, 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }
}
