package com.gempukku.swccgo.achievements.reach;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

/** One ordinary phase, so the reach check that runs on each result can see the table. */
final class ReachNotice {
    private ReachNotice() {
    }

    static void phase(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.PassAllResponses();
    }
}
