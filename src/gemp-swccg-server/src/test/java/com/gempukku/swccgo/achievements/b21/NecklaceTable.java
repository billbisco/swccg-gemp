package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

/**
 * Organa's Ceremonial Necklace (1_226, Dark Utinni Effect): "Deploy on any Yavin 4 site. Target one Imperial. When
 * Imperial reaches target site, 'steal' necklace." Dark's Yavin 4: Docking Bay (1_297) and Yavin 4: Jungle (1_298);
 * a Stormtrooper (1_194, an Imperial) starts at the Docking Bay and the necklace deploys on the Jungle.
 */
final class NecklaceTable {
    private NecklaceTable() {
    }

    static VirtualTableScenario table() {
        return B21Table.open(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("necklace", "1_226");
                    put("dockingBay", "1_297");
                    put("jungle", "1_298");
                    put("stormtrooper", "1_194");
                }});
    }

    /** Dark deploys the necklace on the Jungle, targeting the Stormtrooper at the Docking Bay. */
    static void necklaceOnTheJungle(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetDSCard("dockingBay"));
        scn.MoveLocationToTable(scn.GetDSCard("jungle"));
        scn.MoveCardsToLocation(scn.GetDSCard("dockingBay"), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("necklace"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("necklace"));
        scn.DSChooseCard(scn.GetDSCard("jungle"));
        scn.DSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponses();
    }

    /** Dark's move phase: the Stormtrooper moves from the Docking Bay to the Jungle and 'steals' the necklace. */
    static void stormtrooperReachesTheJungle(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(scn.GetDSCard("stormtrooper"), scn.GetDSCard("jungle"));
        scn.PassAllResponses();
    }
}
