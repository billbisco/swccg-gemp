package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Each side has five systems in hand: Alderaan, Dantooine, Kessel, Tatooine and Yavin 4.
 * A system deploys for free in the deploy phase, so a player can put down any number of them in one turn.
 */
final class LocationsHarness {
    static final List<String> SYSTEMS = List.of("alderaan", "dantooine", "kessel", "tatooine", "yavin");

    private LocationsHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("alderaan", "1_121", "dantooine", "1_122", "kessel", "1_126",
                        "tatooine", "1_127", "yavin", "1_135")),
                new HashMap<>(Map.of("alderaan", "1_281", "dantooine", "1_282", "kessel", "1_288",
                        "tatooine", "1_289", "yavin", "1_296")),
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
        for (String name : SYSTEMS) {
            scn.MoveCardsToLSHand(scn.GetLSCard(name));
            scn.MoveCardsToDSHand(scn.GetDSCard(name));
        }
        return scn;
    }

    /** Light deploys the first {@code count} systems in its deploy phase. */
    static void lightDeploys(VirtualTableScenario scn, int count) {
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (String name : SYSTEMS.subList(0, count)) {
            var system = scn.GetLSCard(name);
            scn.LSDeployLocation(system);
            scn.PassAllResponses();
            // Players take turns acting in a phase. Dark has nothing to do and passes back.
            scn.DSPass();
            assertEquals(Zone.LOCATIONS, system.getZone());
        }
    }

    /** Dark deploys the first {@code count} systems in its deploy phase. */
    static void darkDeploys(VirtualTableScenario scn, int count) {
        scn.SkipToDSTurn(Phase.DEPLOY);
        for (String name : SYSTEMS.subList(0, count)) {
            var system = scn.GetDSCard(name);
            scn.DSDeployLocation(system);
            scn.PassAllResponses();
            // Players take turns acting in a phase. Light has nothing to do and passes back.
            scn.LSPass();
            assertEquals(Zone.LOCATIONS, system.getZone());
        }
    }
}
