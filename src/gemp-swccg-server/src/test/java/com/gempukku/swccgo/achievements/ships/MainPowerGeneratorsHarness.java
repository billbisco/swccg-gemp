package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Target The Main Generator (3_115) fired from an AT-AT Cannon at Hoth: Main Power Generators (1st Marker).
 * Destiny 7 + pilot ability 2 + one Hoth site controlled = 10, more than 8.
 * The cannon's weapon destiny is part of the same total, so a drawn 0 is the miss.
 */
final class MainPowerGeneratorsHarness {
    private MainPowerGeneratorsHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("mpg", "3_61")),
                new HashMap<>(Map.of(
                        "perimeter", "3_144",
                        "blizzard2", "3_155",
                        "cannon", "3_158",
                        "ttmg", "3_115")),
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        var mpg = scn.GetLSCard("mpg");
        var blizzard2 = scn.GetDSCard("blizzard2");
        scn.MoveLocationToTable(mpg);
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), blizzard2);
        scn.AttachCardsTo(blizzard2, scn.GetDSCard("cannon"));
        scn.MoveCardsToHand(scn.GetDSCard("ttmg"));
        scn.SkipToDSTurn(Phase.CONTROL);
        return scn;
    }

    static void fire(VirtualTableScenario scn, int destiny, boolean blowsAway) {
        var mpg = scn.GetLSCard("mpg");
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("ttmg"), "Attempt to 'blow away' Main Power Generators");
        scn.DSExpectDecision("Choose AT-AT Cannon");
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        scn.DSExpectDecision("Choose AT-AT pilot");
        scn.DSChooseCard(scn.GetDSCard("blizzard2"));
        scn.PassAllResponses();
        // A hit makes Light lose 8 Force. A miss costs nothing.
        if (blowsAway) {
            scn.LSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(blowsAway, mpg.isBlownAway());
    }
}
