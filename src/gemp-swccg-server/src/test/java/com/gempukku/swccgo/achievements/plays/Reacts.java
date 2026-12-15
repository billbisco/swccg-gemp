package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Dark battles a Rebel Trooper at Tatooine: Marketplace. Light's Shistavanen Wolfmen ("May move to an adjacent site as
 * a 'react'") wait at the adjacent Tatooine: Mos Eisley and react to the battle (1 Force each, landspeed).
 */
final class Reacts {
    private Reacts() {
    }

    static VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("wolfman1", "1_030");
                    put("wolfman2", "1_030");
                    put("wolfman3", "1_030");
                    put("moseisley", "1_133");
                }},
                new HashMap<>() {{
                    put("kitik", "1_183");
                }});
    }

    /** Dark initiates the battle; Light is asked for responses to it. */
    static void darkBattles(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        var moseisley = scn.GetLSCard("moseisley");
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(moseisley, scn.GetLSCard("wolfman1"), scn.GetLSCard("wolfman2"), scn.GetLSCard("wolfman3"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
    }

    static void react(VirtualTableScenario scn, PhysicalCardImpl wolfman) {
        scn.LSUseCardAction(wolfman, "react");
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassResponses("Use 1 Force");
        scn.PassResponses("as a 'react'");
        scn.PassResponses("MOVING_USING_LANDSPEED");
        scn.PassResponses("MOVED_USING_LANDSPEED");
        assertEquals(scn.GetDSStartingLocation(), wolfman.getAtLocation());
        // Back to the responses to the battle just initiated: Dark first, then Light.
        scn.DSPass();
    }
}
