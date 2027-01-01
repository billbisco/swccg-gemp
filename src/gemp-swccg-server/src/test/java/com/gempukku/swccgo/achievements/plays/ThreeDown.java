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

    /** Kabe (1_014, an alien of ability 1) with Cyborg Construct (5_013) attached, at Light's site. */
    static VirtualTableScenario cyborgScenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("kabe", "1_14");
                    put("construct", "5_13");
                }},
                new HashMap<>());
    }

    /** Cyborg Construct: "Each turn, you may 'store' one card from hand face-down here." Once a turn, three turns. */
    static void storeThree(VirtualTableScenario scn) {
        var kabe = scn.GetLSCard("kabe");
        var construct = scn.GetLSCard("construct");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), kabe);
        scn.AttachCardsTo(kabe, construct);
        for (int i = 1; i <= 3; i++) {
            var card = scn.GetLSFiller(i);
            scn.MoveCardsToHand(card);
            if (i == 2) {
                scn.SkipToDSTurn(Phase.DEPLOY);
                scn.DSPass();
            } else {
                scn.SkipToLSTurn(Phase.DEPLOY);
            }
            scn.LSUseCardAction(construct, "'Store'");
            if (scn.LSGetDecision() != null && scn.LSHasCardChoiceAvailable(card))
                scn.LSChooseCard(card);
            scn.PassAllResponses();
            assertEquals(Zone.STACKED_FACE_DOWN, card.getZone());
            assertEquals(construct, card.getStackedOn());
        }
    }

    /** Tatooine: Bluffs (2_150, 'Bluff Rules') on table. */
    static VirtualTableScenario bluffsScenario() {
        return PlaysTable.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("bluffs", "2_150");
                }});
    }

    /**
     * Bluff Rules: once in each of Dark's deploy phases, Dark places a card from hand face down at Tatooine: Bluffs as a
     * 'bluff card'. Three deploy phases, three bluff cards (Light does not flip any).
     */
    static void bluffThree(VirtualTableScenario scn) {
        var bluffs = scn.GetDSCard("bluffs");
        scn.MoveLocationToTable(bluffs);
        for (int i = 1; i <= 3; i++) {
            var card = scn.GetDSFiller(i);
            scn.MoveCardsToDSHand(card);
            if (i == 1)
                scn.SkipToPhase(Phase.DEPLOY);
            else
                nextDarkDeployPhase(scn);
            scn.DSUseCardAction(bluffs, "Place 'bluff card' here");
            if (scn.DSGetDecision() != null && scn.DSHasCardChoiceAvailable(card))
                scn.DSChooseCard(card);
            scn.PassAllResponses();
            assertEquals(true, card.isBluffCard());
            assertEquals(bluffs, card.getStackedOn());
        }
    }
}
