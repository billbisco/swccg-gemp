package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Dark plays Physical Choke ("Cause one Rebel Trooper to be immediately lost") at one of Light's two Rebel Troopers.
 * Light may answer with I Have A Bad Feeling About This (use 3 Force: retarget an Interrupt which specifies a target
 * to another appropriate target on the same side of the Force).
 */
final class Retarget {
    private Retarget() {
    }

    static VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("feeling", "4_052");
                }},
                new HashMap<>() {{
                    put("choke", "1_264");
                }});
    }

    /** Dark's Physical Choke targets the first trooper; Light is now asked for responses. */
    private static void choke(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.MoveCardsToHand(scn.GetLSCard("feeling"), scn.GetDSCard("choke"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("choke"));
        scn.DSChooseCard(scn.GetLSFiller(1));
    }

    /** Light retargets the Choke from the first trooper to the second, which is lost instead. */
    static void lightRetargets(VirtualTableScenario scn) {
        choke(scn);
        scn.LSPlayCard(scn.GetLSCard("feeling"));
        scn.LSChooseCard(scn.GetLSFiller(1));
        scn.LSChooseCard(scn.GetLSFiller(2));
        scn.PassAllResponses();
        assertEquals(Zone.AT_LOCATION, scn.GetLSFiller(1).getZone());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSFiller(2).getZone());
    }

    /** Light lets the Choke resolve: the first trooper is lost. */
    static void lightLetsItResolve(VirtualTableScenario scn) {
        choke(scn);
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSFiller(1).getZone());
        assertEquals(Zone.AT_LOCATION, scn.GetLSFiller(2).getZone());
    }
}
