package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

/**
 * I'm Here To Rescue You (2_52, Light Used Interrupt): "If you have a spy present at the Detention Block Corridor,
 * target a captive there. Draw destiny. If destiny + ability of spy &gt; ability of captive, target is released.
 * Otherwise, spy is captured." Light's Bothan Spy (7_5, ability 2) is at Death Star: Detention Block Corridor, either
 * Dark's (1_284) or Light's (7_118), where Dark's Stormtrooper (1_194) escorts Light's captive: a Rebel Trooper (1_28,
 * ability 1) or Han Solo (1_11, ability 3). The released captive 'rallies' at the corridor.
 */
final class RescueTable {
    private RescueTable() {
    }

    static VirtualTableScenario table() {
        return B21Table.open(
                new HashMap<>() {{
                    put("spy", "7_5");
                    put("trooper", "1_28");
                    put("han", "1_11");
                    put("rescue", "2_52");
                    put("lightCorridor", "7_118");
                }},
                new HashMap<>() {{
                    put("darkCorridor", "1_284");
                    put("stormtrooper", "1_194");
                }});
    }

    /**
     * Light's deploy phase: Light plays I'm Here To Rescue You with the Bothan Spy on the captive {@code captiveKey} at
     * the corridor {@code corridorKey} ("darkCorridor" or "lightCorridor"), drawing destiny 1. Stops after the destiny.
     */
    static void rescueAttempt(VirtualTableScenario scn, String corridorKey, String captiveKey) {
        var corridor = corridorKey.equals("darkCorridor") ? scn.GetDSCard(corridorKey) : scn.GetLSCard(corridorKey);
        var captive = scn.GetLSCard(captiveKey);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, scn.GetDSCard("stormtrooper"), scn.GetLSCard("spy"), captive);
        scn.CaptureCardWith(scn.GetDSCard("stormtrooper"), captive);
        scn.MoveCardsToLSHand(scn.GetLSCard("rescue"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(2);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(scn.GetLSCard("rescue"));
        scn.LSChooseCard(scn.GetLSCard("spy"));
        scn.LSChooseCard(captive);
    }

    /** After {@link #rescueAttempt} on the Rebel Trooper: 1 + 2 &gt; 1, the trooper is released and 'rallies'. */
    static void trooperRallies(VirtualTableScenario scn) {
        scn.PassAllResponsesUntil("Choose release option for");
        scn.LSChooseRally();
        scn.PassAllResponses();
    }

    /** After {@link #rescueAttempt} on Han: 1 + 2 is not &gt; 3, so the spy is captured instead and
     * Dark imprisons it at the corridor. */
    static void spyIsCaptured(VirtualTableScenario scn) {
        scn.PassAllResponsesUntil("Choose option for capturing");
        scn.DSChoose("Imprisonment");
        scn.PassAllResponses();
    }
}
