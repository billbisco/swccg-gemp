package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

/**
 * Dark's Sarlacc (7_214) at Tatooine: Great Pit Of Carkoon (6_170): ferocity 4 + destiny; "anything it eats is placed
 * out of play". It attacks a Light character there in Dark's battle phase: Luke Skywalker (1_19, power 3) or a Rebel
 * Trooper (1_28, power 1).
 */
final class SarlaccTable {
    private SarlaccTable() {
    }

    static VirtualTableScenario table() {
        return B21Table.open(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("sarlacc", "7_214");
                    put("pit", "6_170");
                }});
    }

    /** The Sarlacc attacks the Rebel Trooper at the Great Pit with ferocity destiny {@code destiny}. */
    static void sarlaccAttacksTheTrooper(VirtualTableScenario scn, int destiny) {
        attack(scn, scn.GetLSCard("trooper"), destiny);
        // Ferocity destiny, the defeat, the eat and the placing out of play each open a response window.
        scn.PassAllResponsesUntil("Choose Battle action");
    }

    /**
     * The Sarlacc attacks Luke at the Great Pit with ferocity destiny {@code destiny}. Luke (ability 4) may draw a
     * destiny against it; Light declines.
     */
    static void sarlaccAttacksLuke(VirtualTableScenario scn, int destiny) {
        attack(scn, scn.GetLSCard("luke"), destiny);
        scn.PassAllResponsesUntil("Do you want to draw 1 destiny?");
        scn.LSChooseNo();
        scn.PassAllResponsesUntil("Choose Battle action");
    }

    private static void attack(VirtualTableScenario scn, PhysicalCardImpl victim, int destiny) {
        var pit = scn.GetDSCard("pit");
        scn.MoveLocationToTable(pit);
        scn.MoveCardsToLocation(pit, scn.GetDSCard("sarlacc"), victim);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("sarlacc"), "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
    }
}
