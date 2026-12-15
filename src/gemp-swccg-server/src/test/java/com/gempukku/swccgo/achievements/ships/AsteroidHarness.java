package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Kessel and its asteroid sector the Big One (4_082), where asteroid rules are in effect. At the end of a player's
 * control phase the opponent draws asteroid destiny against each of that player's starships there; a destiny more
 * than the starship's maneuver makes it lost.
 * Light: a Y-wing (maneuver 3). Dark: a TIE Advanced x1 (maneuver 2).
 */
final class AsteroidHarness {
    private AsteroidHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("kessel", "1_126", "bigOne", "4_082", "ywing", "1_147")),
                new HashMap<>(Map.of("tie", "1_303")),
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
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveLocationToTable(scn.GetLSCard("bigOne"));
        return scn;
    }

    /** The Y-wing sits at the Big One through Light's control phase; Dark draws {@code destiny} at its end. */
    static void darkDrawsAgainstTheYwing(VirtualTableScenario scn, int destiny) {
        // Put the ship there once the control phase has started, so no earlier control phase draws against it.
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetLSCard("bigOne"), scn.GetLSCard("ywing"));
        assertEquals(3, scn.GetManeuver(scn.GetLSCard("ywing")), scn.epsilon);
        scn.PrepareDSDestiny(destiny);
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Deploy action");
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetDSDestiny(destiny).getZone());
    }

    /** The TIE sits at the Big One through Dark's control phase; Light draws {@code destiny} at its end. */
    static void lightDrawsAgainstTheTie(VirtualTableScenario scn, int destiny) {
        // Put the ship there once the control phase has started, so no earlier control phase draws against it.
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetLSCard("bigOne"), scn.GetDSCard("tie"));
        assertEquals(2, scn.GetManeuver(scn.GetDSCard("tie")), scn.epsilon);
        scn.PrepareLSDestiny(destiny);
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Deploy action");
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetLSDestiny(destiny).getZone());
    }
}
