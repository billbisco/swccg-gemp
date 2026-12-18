package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

/** Space device rows of batch 23 (cards listed in each test file). Both players start at a space system. */
final class SpaceTable {
    private SpaceTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("pilot", "1_27");
                    put("pilot2", "1_27");
                    put("xwlc", "7_162");
                    put("tc", "1_39");
                    put("claw", "4_11");
                    put("r2", "2_14");
                    put("extinguisher", "2_25");
                    put("corvette", "1_140");
                    put("r5d4", "2_15");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("stalker", "3_152");
                    put("isd", "1_302");
                    put("tie", "1_304");
                    put("tie2", "1_304");
                    put("tiepilot", "1_180");
                    put("beacon", "7_217");
                    put("boba", "7_167");
                    put("kessel", "1_288");
                    put("lateral", "1_222");
                    put("trap", "2_124");
                    put("septoid", "2_109");
                    put("snake", "4_113");
                    put("stormtrooper", "1_194");
                    put("desert", "6_169");
                }},
                30,
                30,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }
}
