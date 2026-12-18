package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.Map;

/**
 * 'Damaging' a Podracer during the race in {@link PodraceTable} (Anakin's Podracer and Sebulba's Podracer, destiny 3
 * each). Pit Crews (11_84, Dark Interrupt) and Losing Track (11_37, Light Interrupt), LOST: "Target a Podracer. Draw
 * destiny. If destiny &gt; Podracer's destiny number, target Podracer is 'damaged.'"
 */
final class DamageTable {
    private DamageTable() {
    }

    static VirtualTableScenario ready() {
        return PodraceTable.ready(true, true, Map.of("losingTrack", "11_37"), Map.of("pitCrews", "11_84"));
    }

    /** In Dark's control phase, just after the race starts (Light acts first): Light passes, Dark plays Pit Crews. */
    static void darkPlaysPitCrews(VirtualTableScenario scn, PhysicalCardImpl podracer, int destiny) {
        scn.MoveCardsToDSHand(scn.GetDSCard("pitCrews"));
        PodraceTable.initiate(scn);
        scn.LSPass();
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("pitCrews"), "Make a Podracer 'damaged'");
        scn.DSExpectDecision("Choose Podracer");
        scn.DSChooseCard(podracer);
        scn.PassAllResponses();
    }

    /** In Dark's control phase, just after the race starts, Light plays Losing Track. */
    static void lightPlaysLosingTrack(VirtualTableScenario scn, PhysicalCardImpl podracer, int destiny) {
        scn.MoveCardsToLSHand(scn.GetLSCard("losingTrack"));
        PodraceTable.initiate(scn);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("losingTrack"), "Make a Podracer 'damaged'");
        scn.LSExpectDecision("Choose Podracer");
        scn.LSChooseCard(podracer);
        scn.PassAllResponses();
    }
}
