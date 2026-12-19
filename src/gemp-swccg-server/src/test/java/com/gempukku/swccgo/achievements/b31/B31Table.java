package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

/**
 * The table most batch b31 tests start from: default starting sites (Light: Cloud City: Chasm Walkway, Dark:
 * Tatooine: Marketplace), 20 filler cards a side (Light: Rebel Trooper, Dark: Stormtrooper), Open format. Each test
 * names its own real cards.
 */
final class B31Table {
    private B31Table() {
    }

    static VirtualTableScenario open(HashMap<String, String> light, HashMap<String, String> dark) {
        return open(light, dark, 20);
    }

    /** As {@link #open(HashMap, HashMap)}, with {@code fillers} filler cards a side (more Force to spend). */
    static VirtualTableScenario open(HashMap<String, String> light, HashMap<String, String> dark, int fillers) {
        return new VirtualTableScenario(light, dark, fillers, fillers,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }
}
