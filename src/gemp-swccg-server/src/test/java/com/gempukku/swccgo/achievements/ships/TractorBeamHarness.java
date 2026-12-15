package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tractor Beam (2_115) on Devastator at Tatooine, against Light's Corellian Corvette (armor 4).
 * Dark battles there: power 9 against 5, so Light owes 4 battle damage and pays it from its Reserve Deck. As the
 * battle ends, Dark uses the tractor beam (2 Force) on the Corvette, the only target: destiny more than 4 captures it.
 */
final class TractorBeamHarness {
    private TractorBeamHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("corvette", "1_140")),
                new HashMap<>(Map.of("tatooine", "1_289", "devastator", "1_301", "tractor", "2_115")),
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
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("devastator"), scn.GetLSCard("corvette"));
        scn.AttachCardsTo(scn.GetDSCard("devastator"), scn.GetDSCard("tractor"));
        return scn;
    }

    static void battleAndUseTheTractorBeam(VirtualTableScenario scn, int destiny) {
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(5);
        scn.DSInitiateBattle(scn.GetDSCard("tatooine"));
        scn.SkipToDamageSegment(false);
        assertEquals(4, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PrepareDSDestiny(destiny);
        scn.DSExpectDecision("about to end");
        scn.DSChooseAction("Use tractor beam");
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Battle action");
    }
}
