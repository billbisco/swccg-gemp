package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

/**
 * Carbon-Freezing (5_114, Dark) on Cloud City: Carbonite Chamber (5_166; adds 2 while Dark controls it), with Carbonite
 * Chamber Console (5_107, adds 3) and Ugnaughts (5_105, each adds 1 while at the Carbonite Chamber): Carbon-Freezing
 * destiny &gt; 10 freezes the captive and Light loses 8 Force. Light's Han Solo is the captive, escorted by a
 * Stormtrooper at the Carbonite Chamber.
 */
final class ChamberHarness {
    private ChamberHarness() {
    }

    static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>() {{
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("chamber", "5_166");
                    put("freezing", "5_114");
                    put("console", "5_107");
                    put("ugnaught1", "5_105");
                    put("ugnaught2", "5_105");
                }});
    }

    /**
     * Dark's control phase: Carbon-Freezing on Han Solo at the Carbonite Chamber with {@code destiny} on top, and
     * {@code ugnaughts} (1 or 2) of Dark's Ugnaughts at the chamber; any other Ugnaught waits at Dark's Marketplace.
     */
    static void carbonFreezeHan(VirtualTableScenario scn, int ugnaughts, int destiny) {
        var chamber = scn.GetDSCard("chamber");
        var han = scn.GetLSCard("han");
        scn.MoveLocationToTable(chamber);
        scn.AttachCardsTo(chamber, scn.GetDSCard("freezing"), scn.GetDSCard("console"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("stormtrooper"), scn.GetDSCard("ugnaught1"));
        scn.MoveCardsToLocation(ugnaughts >= 2 ? chamber : scn.GetDSStartingLocation(), scn.GetDSCard("ugnaught2"));
        scn.CaptureCardWith(scn.GetDSCard("stormtrooper"), han);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);

        scn.DSUseCardAction(scn.GetDSCard("freezing"), "Perform Carbon-Freezing");
        scn.DSChooseCard(han);
        scn.PassAllResponses();
    }
}
