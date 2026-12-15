package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertTrue;

/**
 * Revolution (1_062, Light Side Effect): "Use 3 Force to deploy on any location. Rotate the location."
 * Dark's Tatooine and Light's Kessel are on the table; Light holds Revolution, and Dantooine to deploy later.
 */
final class RevolutionHarness {
    private RevolutionHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("revolution", "1_062", "kessel", "1_126", "dantooine", "1_122")),
                new HashMap<>(Map.of("tatooine", "1_289")),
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
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLSHand(scn.GetLSCard("revolution"), scn.GetLSCard("dantooine"));
        return scn;
    }

    /** Light uses 3 Force to deploy Revolution on {@code location}, which rotates. Dark acts next. */
    static void lightDeploysRevolutionOn(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSDeployCard(scn.GetLSCard("revolution"));
        scn.LSExpectDecision("Choose where to deploy");
        scn.LSChooseCard(location);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Deploy action");
        assertTrue(location.isInverted());
    }
}
