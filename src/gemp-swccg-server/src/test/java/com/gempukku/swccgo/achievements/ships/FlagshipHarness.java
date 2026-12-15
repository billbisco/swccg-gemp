package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Bravo Fighter (14_058) landed at Blockade Flagship: Docking Bay, with the Blockade Flagship at Tatooine.
 * In Light's control phase it attempts to 'blow away' the Flagship: destiny 7 is more than 6 and it succeeds;
 * destiny 6 is not more than 6 and it fails.
 */
final class FlagshipHarness {
    private FlagshipHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("bravo", "14_058")),
                new HashMap<>(Map.of("tatooine", "1_289", "flagship", "14_114", "bay", "14_111")),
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
        var tatooine = scn.GetDSCard("tatooine");
        var bay = scn.GetDSCard("bay");
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("flagship"));
        scn.MoveCardsToLocation(bay, scn.GetLSCard("bravo"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    /** Destiny 7: Bravo Fighter goes to Light's Used Pile and the Flagship is blown away. */
    static void blowAway(VirtualTableScenario scn) {
        attempt(scn, 7);
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetLSCard("bravo").getZone());
        assertEquals(Zone.OUT_OF_PLAY, scn.GetDSCard("flagship").getZone());
    }

    /** Destiny 6: the attempt fails and both ships stay. */
    static void miss(VirtualTableScenario scn) {
        attempt(scn, 6);
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("bravo").getZone());
        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("flagship").getZone());
    }

    private static void attempt(VirtualTableScenario scn, int destiny) {
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("bravo"), "Attempt to 'blow away' Blockade Flagship");
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Control action");
    }
}
