package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Deactivate The Shield Generator (8_043) on Endor: Bunker, which Light controls with an Endor Scout Trooper (a Rebel).
 * In Light's control phase it draws two destiny: 7 + 6 = 13 is more than 12 and the Bunker is blown away (Dark loses
 * 8 Force); 6 + 6 = 12 is not more than 12 and nothing happens. There is no Back Door, so the trooper is lost with
 * the Bunker.
 */
final class BunkerHarness {
    private BunkerHarness() {
    }

    /** {@code lightsOwnBunker} only picks which side's Endor: Bunker card is on the table. */
    static VirtualTableScenario ready(boolean lightsOwnBunker) {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("dtsg", "8_043", "scout", "8_010", "bunker", "8_070")),
                new HashMap<>(Map.of("bunker", "8_160")),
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
        var bunker = lightsOwnBunker ? scn.GetLSCard("bunker") : scn.GetDSCard("bunker");
        scn.MoveLocationToTable(bunker);
        scn.AttachCardsTo(bunker, scn.GetLSCard("dtsg"));
        scn.MoveCardsToLocation(bunker, scn.GetLSCard("scout"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    /** Destinies 7 and 6: the Bunker is blown away and Dark loses 8 Force. */
    static void blowAway(VirtualTableScenario scn, PhysicalCardImpl bunker) {
        int darkBefore = scn.GetDSReserveDeckCount() + scn.GetDSForcePileCount() + scn.GetDSUsedPileCount();
        attempt(scn, 7, 6);
        scn.DSExpectDecision("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Control action");
        assertEquals(8, darkBefore - scn.GetDSReserveDeckCount() - scn.GetDSForcePileCount() - scn.GetDSUsedPileCount());
        assertTrue(bunker.isBlownAway());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("dtsg").getZone());
    }

    /** Destinies 6 and 6: 12 is not more than 12, so the Bunker stays. */
    static void miss(VirtualTableScenario scn, PhysicalCardImpl bunker) {
        attempt(scn, 6, 6);
        scn.DSExpectDecision("Choose Control action");
        assertFalse(bunker.isBlownAway());
        assertEquals(Zone.ATTACHED, scn.GetLSCard("dtsg").getZone());
    }

    private static void attempt(VirtualTableScenario scn, int first, int second) {
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(second), scn.GetLSDestiny(first));
        scn.LSUseCardAction(scn.GetLSCard("dtsg"), "Attempt to 'blow away' Bunker");
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();
        scn.PassAllResponses();
    }
}
