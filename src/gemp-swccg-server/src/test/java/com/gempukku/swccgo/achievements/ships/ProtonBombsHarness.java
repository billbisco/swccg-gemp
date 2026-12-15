package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.Map;

/**
 * Proton Bombs (4_179) on a TIE Bomber at Tatooine. When Dark initiates a Force drain at Tatooine, it may fire them
 * at a related interior site, Tatooine: Cantina. Destiny more than 4 collapses the site.
 */
final class ProtonBombsHarness {
    private ProtonBombsHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("tatooine", "1_127", "cantina", "1_128")),
                new HashMap<>(Map.of("bomber", "4_173", "bombs", "4_179")),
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
        var tatooine = scn.GetLSCard("tatooine");
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("bomber"));
        scn.AttachCardsTo(scn.GetDSCard("bomber"), scn.GetDSCard("bombs"));
        return scn;
    }

    /** Dark drains at Tatooine and answers with the bombs at the Cantina, drawing {@code destiny}. Light pays the drain. */
    static void drainAndBomb(VirtualTableScenario scn, int destiny) {
        var tatooine = scn.GetLSCard("tatooine");
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.PrepareDSDestiny(destiny);
        scn.DSForceDrainAt(tatooine);
        scn.LSPass();
        scn.DSChooseAction("Fire Proton Bombs");
        scn.DSExpectDecision("Choose target");
        scn.DSChooseCard(scn.GetLSCard("cantina"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        // Players take turns in the control phase: Light acts next.
        scn.LSExpectDecision("Choose Control action");
    }
}
