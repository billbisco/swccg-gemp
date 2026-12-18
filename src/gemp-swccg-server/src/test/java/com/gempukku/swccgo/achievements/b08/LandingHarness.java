package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * You May Start Your Landing (11_077) on Dark's side of the table: "During your control phase opponent loses 1 Force
 * for each marker site you occupy with an AT-AT." Blizzard 2 (3_155), Tempest 1 (8_170) and Dune Walker (7_313)
 * all have permanent pilots. Marker sites: Hoth: Defensive Perimeter (3rd Marker), Hoth: North Ridge (4th Marker),
 * Hoth: Ice Plains (5th Marker).
 */
final class LandingHarness {
    private LandingHarness() {
    }

    static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>(),
                new HashMap<>() {{
                    put("landing", "11_77");
                    put("perimeter", "3_144");
                    put("ridge", "3_149");
                    put("plains", "3_148");
                    put("blizzard2", "3_155");
                    put("tempest1", "8_170");
                    put("dune", "7_313");
                }});
    }

    /** Puts the Effect on table and one piloted AT-AT at each of the first {@code walkers} marker sites. */
    static void setUp(VirtualTableScenario scn, int walkers) {
        scn.StartGame();
        var sites = new String[]{"perimeter", "ridge", "plains"};
        var atats = new String[]{"blizzard2", "tempest1", "dune"};
        for (String site : sites)
            scn.MoveLocationToTable(scn.GetDSCard(site));
        for (int i = 0; i < walkers; i++)
            scn.MoveCardsToLocation(scn.GetDSCard(sites[i]), scn.GetDSCard(atats[i]));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("landing"));
    }

    /** In Dark's control phase Dark uses the Effect; Light pays {@code force} from its Reserve Deck. */
    static void darkUsesTheEffect(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        int lostBefore = scn.GetLSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("landing"), "Make opponent lose " + force + " Force");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lostBefore + force, scn.GetLSLostPileCount());
    }
}
