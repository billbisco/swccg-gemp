package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Plays Commence Primary Ignition (2_130) at a planet the Death Star is orbiting.
 * Two Death Star sites and no sites at the planet: Y = 2, X = 0, Z = 0.
 * Destiny 7 makes 9, which is more than 8. Destiny 6 makes 8, which misses.
 */
final class CommencePrimaryIgnitionHarness {
    private CommencePrimaryIgnitionHarness() {
    }

    static VirtualTableScenario table(String planetKey, String planetId) {
        return new VirtualTableScenario(
                new HashMap<>(Map.of(planetKey, planetId)),
                new HashMap<>(Map.of(
                        "ignition", "2_130",
                        "deathStar", "2_143",
                        "laser", "2_161",
                        "corridor", "1_284",
                        "bay", "1_285")),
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
    }

    /** Death Star orbiting {@code planetTitle}, Superlaser aboard, two Death Star sites, ignition in hand. */
    static VirtualTableScenario armed(String planetKey, String planetId, String planetTitle) {
        var scn = table(planetKey, planetId);
        scn.StartGame();
        var deathStar = scn.GetDSCard("deathStar");
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(scn.GetLSCard(planetKey));
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.AttachCardsTo(deathStar, scn.GetDSCard("laser"));
        deathStar.setSystemOrbited(planetTitle);
        scn.MoveCardsToDSHand(scn.GetDSCard("ignition"));
        scn.SkipToDSTurn(Phase.CONTROL);
        return scn;
    }

    static PhysicalCardImpl fire(VirtualTableScenario scn, String planetKey, int destiny, boolean blowsAway) {
        var planet = scn.GetLSCard(planetKey);
        scn.PrepareDSDestiny(destiny);
        // destiny + Y 2 - Z 0. 7 + 2 = 9 > 8. 6 + 2 = 8, which is not more than 8.
        scn.DSPlayCard(scn.GetDSCard("ignition"));
        scn.PassAllResponses();
        // The system is marked blown away only after the Force loss from the shot is paid.
        payForceLoss(scn);
        assertEquals(blowsAway, planet.isBlownAway());
        return planet;
    }

    private static void payForceLoss(VirtualTableScenario scn) {
        for (int i = 0; i < 12 && (scn.AwaitingLSForceLossPayment() || scn.AwaitingDSForceLossPayment()); i++) {
            if (scn.AwaitingLSForceLossPayment())
                scn.LSPayForceLossFromReserveDeck();
            else
                scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
    }

    static VirtualTableScenario hoth(int destiny, boolean blowsAway) {
        var scn = armed("hoth", "3_55", Title.Hoth);
        fire(scn, "hoth", destiny, blowsAway);
        return scn;
    }

    static VirtualTableScenario yavin(int destiny, boolean blowsAway) {
        var scn = armed("yavin", "1_135", Title.Yavin_4);
        fire(scn, "yavin", destiny, blowsAway);
        return scn;
    }
}
