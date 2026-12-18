package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.Map;

/**
 * Shared setup for the starfighter-duel orders: I'll Try Spinning (14_1) and The Deflector Shield Is Too Strong (14_68).
 * Light's Naboo Defense Fighter (12_90: power 2 + 1 at Naboo, maneuver 4) and Dark's Droid Starfighter (12_181: power
 * 3 - 1 without a droid control ship, maneuver 3) meet at Naboo (12_78); a second pair is an X-wing (1_146, power 3) and
 * another Droid Starfighter. The duel is played through the order's own control phase action.
 */
final class SpinHarness {
    private SpinHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of("naboo", "12_78", "n1", "12_90", "spinning", "14_1", "xwing", "1_146"),
                Map.of("droid", "12_181", "droid2", "12_181", "shield", "14_68"));
        scn.StartGame();
        var naboo = scn.GetLSCard("naboo");
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, scn.GetLSCard("n1"), scn.GetDSCard("droid"));
        return scn;
    }

    /**
     * Light uses I'll Try Spinning in its control phase: its N-1 against Dark's Droid Starfighter. Light draws
     * {@code lightDestiny} (total + 3 + 4), Dark draws {@code darkDestiny} (total + 2); the lower total is lost.
     */
    static void lightSpins(VirtualTableScenario scn, int lightDestiny, int darkDestiny) {
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("spinning"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(lightDestiny);
        scn.PrepareDSDestiny(darkDestiny);
        scn.LSUseCardAction(scn.GetLSCard("spinning"));
        scn.LSChooseCard(scn.GetLSCard("n1"));
        scn.LSChooseCard(scn.GetDSCard("droid"));
        scn.PassAllResponses();
    }

    /**
     * Dark uses The Deflector Shield Is Too Strong in its control phase: a second Droid Starfighter against Light's
     * X-wing at Naboo. Dark draws {@code darkDestiny} (total + 2 + 3), Light draws {@code lightDestiny} (total + 3).
     */
    static void darkSpins(VirtualTableScenario scn, int darkDestiny, int lightDestiny) {
        var naboo = scn.GetLSCard("naboo");
        scn.MoveCardsToLocation(naboo, scn.GetDSCard("droid2"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(darkDestiny);
        scn.PrepareLSDestiny(lightDestiny);
        scn.DSUseCardAction(scn.GetDSCard("shield"));
        scn.DSChooseCard(scn.GetDSCard("droid2"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
    }
}
