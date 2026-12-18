package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

/** Device rows of batch 23 (cards listed in each test file). */
final class DeviceTable {
    private DeviceTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("r2", "2_14");
                    put("c3po", "1_5");
                    put("r5d4", "2_15");
                    put("kabe", "1_14");
                    put("construct", "5_13");
                    put("trooper2", "1_28");
                    put("blaster", "1_152");
                    put("hand", "5_12");
                    put("vhand", "1106_4");
                    put("backpack", "4_12");
                    put("binoculars", "1_35");
                    put("sensorscope", "4_9");
                    put("jawa", "1_12");
                    put("trooper", "1_28");
                    put("caller", "1_34");
                    put("bolt", "1_38");
                    put("bolt2", "1_38");
                    put("bolt3", "1_38");
                    put("dos", "5_22");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("stormtrooper2", "1_194");
                    put("ev9d9", "6_102");
                    put("caller", "1_200");
                    put("bolt", "1_205");
                    put("bolt2", "1_205");
                    put("detector", "1_202");
                    put("detector2", "1_202");
                    put("detector3", "1_202");
                    put("wuher", "1_198");
                    put("workshop", "6_163");
                    put("corridor", "1_284");
                    put("array", "5_108");
                    put("aiiii", "5_130");
                    put("prescott", "7_172");
                    put("torture", "6_158");
                    put("cantina", "1_290");
                    put("rifle", "1_312");
                    put("disarmed", "1_214");
                    put("maul", "11_54");
                    put("maulbinoculars", "11_67");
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
}
