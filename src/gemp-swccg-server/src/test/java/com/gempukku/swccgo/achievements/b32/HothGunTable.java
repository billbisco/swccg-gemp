package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.Map;

/**
 * Ground weapons and their power sources, at the Hoth: Ice Plains (5th Marker, 3_148) and Hoth: Main Power Generators
 * (1st Marker, 3_61, Light Side text: "Your artillery weapons here are powered").
 * <ul>
 *     <li>Blaster Rifle (1_312 Dark, 1_153 Light): "May target a character, creature or vehicle using 2 Force. Draw
 *     destiny. Target hit if destiny +1 &gt; defense value."</li>
 *     <li>Portable Fusion Generator (3_96 Dark, 4_13 Light): "Deploy on any warrior. When that warrior fires a blaster
 *     rifle or artillery weapon, adds 1 to each of that weapon's destiny draws." A fusion generator present also powers
 *     artillery.</li>
 *     <li>E-web Blaster (3_159, Dark artillery): "Your warrior present may target a ... character ... using 2 Force. Draw
 *     destiny. Target hit if destiny +1 &gt; defense value." Power droid EG-6 (1_175).</li>
 *     <li>Medium Repeating Blaster Cannon (3_77, Light artillery): "Your warrior present may target up to two characters
 *     ... Draw two destiny. Target(s) hit if total destiny &gt; total defense value." Power droid EG-4 (3_8).</li>
 * </ul>
 * Warriors: Snowtroopers (3_91) and Echo Base Troopers (3_6); target Rebel Trooper (1_28). Every defense value here is
 * ability 1.
 */
final class HothGunTable {
    private HothGunTable() {
    }

    static VirtualTableScenario table() {
        var scn = B32Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("echo", "3_6");
                    put("rifle", "1_153");
                    put("pfg", "4_13");
                    put("cannon", "3_77");
                    put("eg4", "3_8");
                    put("generators", "3_61");
                }},
                new HashMap<>() {{
                    put("plains", "3_148");
                    put("snow", "3_91");
                    put("rifle", "1_312");
                    put("pfg", "3_96");
                    put("eweb", "3_159");
                    put("eg6", "1_175");
                }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        return scn;
    }

    static PhysicalCardImpl plains(VirtualTableScenario scn) {
        return scn.GetDSCard("plains");
    }

    static PhysicalCardImpl generators(VirtualTableScenario scn) {
        return scn.GetLSCard("generators");
    }

    /** Dark battles at {@code site} (1 Force) with 4 more Force, and has the first weapons segment action. */
    static void darkBattlesAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(5);
        scn.DSInitiateBattle(site);
        scn.DSExpectDecision("weapons segment");
    }

    /** Light battles at {@code site} (1 Force) with 4 more Force, and has the first weapons segment action. */
    static void lightBattlesAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(5);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.LSExpectDecision("weapons segment");
    }

    /** Dark's Blaster Rifle fires at the Rebel Trooper, weapon destiny {@code destiny}. */
    static void darkFiresTheRifle(VirtualTableScenario scn, int destiny) {
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
    }

    /** Light's Blaster Rifle fires at the Snowtrooper, weapon destiny {@code destiny}. */
    static void lightFiresTheRifle(VirtualTableScenario scn, int destiny) {
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("snow"));
        scn.PassAllResponses();
    }

    /** The Snowtrooper fires the E-web Blaster at the Rebel Trooper, weapon destiny {@code destiny}. */
    static void darkFiresTheEweb(VirtualTableScenario scn, int destiny) {
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("eweb"), "Fire");
        scn.DSChooseCard(scn.GetDSCard("snow"));
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
    }

    /** The Echo Base Trooper fires the Medium Repeating Blaster Cannon at the Snowtrooper; two weapon destiny. */
    static void lightFiresTheCannon(VirtualTableScenario scn, int first, int second) {
        scn.PrepareLSDestiny(second);
        scn.PrepareLSDestiny(first);
        scn.LSUseCardAction(scn.GetLSCard("cannon"), "Fire");
        scn.LSChooseCard(scn.GetLSCard("echo"));
        scn.LSChooseCard(scn.GetDSCard("snow"));
        scn.PassAllResponses();
    }
}
