package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Rennek (power 1, a warrior): "Up to three times per turn, may use 1 Force to cumulatively add 1 to his power for
 * remainder of turn." In Light's turn a Remote at his site ("Once during each of your control phases ... select one
 * character present to be power or forfeit +1 for remainder of turn") and Saitorr Kal Fas deployed on him in the
 * deploy phase ("Deploy on your warrior. That character is power +1.") give the other two points. Dark passes after
 * each Light action.
 */
final class Rennek {
    private Rennek() {
    }

    static VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("rennek", "6_035");
                    put("remote", "2_028");
                    put("saitorr", "1_064"); // Saitorr Kal Fas on a warrior: power +1
                }},
                new HashMap<>());
    }

    /** Rennek (and the Remote when {@code withRemote}) at Light's site; Light's control phase with 8 Force. */
    static void setUp(VirtualTableScenario scn, boolean withRemote) {
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("rennek"));
        if (withRemote)
            scn.MoveCardsToLocation(site, scn.GetLSCard("remote"));
        scn.MoveCardsToLSHand(scn.GetLSCard("saitorr"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(8);
    }

    static void remotePowerPlusOne(VirtualTableScenario scn) {
        scn.LSUseCardAction(scn.GetLSCard("remote"), "Make a character power +1");
        scn.LSChooseCard(scn.GetLSCard("rennek"));
        scn.PassAllResponses();
        scn.DSPass();
    }

    /** In Light's deploy phase, Saitorr Kal Fas deploys on Rennek ("Deploy on your warrior. That character is power +1."). */
    static void saitorrOnRennek(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("saitorr"));
        scn.LSChooseCard(scn.GetLSCard("rennek"));
        scn.PassAllResponses();
        scn.DSPass();
        assertEquals(scn.GetLSCard("rennek"), scn.GetLSCard("saitorr").getAttachedTo());
    }

    /** Rennek uses 1 Force to add 1 to his power. */
    static void addOne(VirtualTableScenario scn) {
        scn.LSUseCardAction(scn.GetLSCard("rennek"), "Add 1 to power");
        scn.PassAllResponses();
        scn.DSPass();
    }

    /** Remote +1, Saitorr Kal Fas +1, then Rennek three times: 1 + 1 + 1 + 3 = 6. */
    static void powerSix(VirtualTableScenario scn) {
        setUp(scn, true);
        remotePowerPlusOne(scn);
        saitorrOnRennek(scn);
        addOne(scn);
        addOne(scn);
        addOne(scn);
        assertEquals(6, scn.GetPower(scn.GetLSCard("rennek")));
    }

    /** No Remote: Saitorr Kal Fas +1 and Rennek three times: 1 + 1 + 3 = 5. */
    static void powerFive(VirtualTableScenario scn) {
        setUp(scn, false);
        saitorrOnRennek(scn);
        addOne(scn);
        addOne(scn);
        addOne(scn);
        assertEquals(5, scn.GetPower(scn.GetLSCard("rennek")));
    }
}
