package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Hem Dazon: "Once during each of your deploy phases, may place, face down, one card from hand or Force Pile under Hem,
 * as 'salt consumption.'" One card goes under him in each of Dark's deploy phases.
 */
final class ThreeDown {
    private ThreeDown() {
    }

    static VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("hem", "2_090");
                }});
    }

    static void setUp(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("hem"));
        scn.MoveCardsToHand(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.SkipToPhase(Phase.DEPLOY);
    }

    /** Hem takes {@code card} from Dark's hand face down; then Light passes. */
    static void salt(VirtualTableScenario scn, PhysicalCardImpl card) {
        scn.DSUseCardAction(scn.GetDSCard("hem"), "salt");
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertEquals(Zone.STACKED_FACE_DOWN, card.getZone());
        assertEquals(scn.GetDSCard("hem"), card.getStackedOn());
    }

    static void nextDarkDeployPhase(VirtualTableScenario scn) {
        scn.LSPass();
        scn.SkipToDSTurn(Phase.DEPLOY);
    }
}
