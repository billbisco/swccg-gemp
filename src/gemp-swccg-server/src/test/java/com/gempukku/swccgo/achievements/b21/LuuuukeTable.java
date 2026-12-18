package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

/**
 * Luke? Luuuuke! (1_223, Dark Utinni Effect): "Deploy on any Tatooine site. Target any Rebel. Target is power and
 * forfeit -1 (-3 if target is Luke). If Rebel's forfeit reaches zero, Rebel is lost." Dark deploys it on its Tatooine:
 * Marketplace; Light's Rebels wait at Light's Cloud City: Chasm Walkway: Rebel Guard (1_26, forfeit 1) and Rebel
 * Trooper (1_28, forfeit 2).
 */
final class LuuuukeTable {
    private LuuuukeTable() {
    }

    static VirtualTableScenario table() {
        return B21Table.open(
                new HashMap<>() {{
                    put("guard", "1_26");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("luuuuke", "1_223");
                }});
    }

    /** Dark's deploy phase: Luke? Luuuuke! on the Marketplace, targeting {@code rebel} at the Chasm Walkway. */
    static void luuuukeTargets(VirtualTableScenario scn, PhysicalCardImpl rebel) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("guard"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("luuuuke"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("luuuuke"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.DSChooseCard(rebel);
        scn.PassAllResponses();
    }
}
