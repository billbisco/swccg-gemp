package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Commence Primary Ignition (2_130, Dark Epic Event): "During your control phase, fire superlaser as follows: Name the
 * System: Use X Force to target a planet system Death Star is orbiting. You May Fire When Ready: Draw destiny. Stand By:
 * If (destiny + Y - Z) &gt; 8, target system is 'blown away' and this card is lost. Otherwise, this card is used ...
 * X = total sites at target. Y = total Death Star sites where opponent has no presence. Z = opponent's choice of X or
 * total sites at one Rebel Base (Yavin 4 or Hoth)."
 * <p>
 * Light's Alderaan (1_121) and Dantooine (1_122) are on table with no sites, the Death Star (2_143) carries its
 * Superlaser (2_161) and has two sites (1_284, 1_285): X = 0, Y = 2, Z = 0. Destiny 7 makes 9 (&gt; 8, a hit), destiny 6
 * makes 8 (a miss). Dark holds two copies of Commence Primary Ignition: a hit loses the copy that fired.
 */
final class SuperlaserTable {
    private SuperlaserTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alderaan", "1_121");
                    put("dantooine", "1_122");
                }},
                new HashMap<>() {{
                    put("ignition1", "2_130");
                    put("ignition2", "2_130");
                    put("deathStar", "2_143");
                    put("laser", "2_161");
                    put("corridor", "1_284");
                    put("bay", "1_285");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Both planets and the armed Death Star on table, the Death Star orbiting {@code planetTitle}; both copies in Dark's hand. */
    static void arm(VirtualTableScenario scn, String planetTitle) {
        var deathStar = scn.GetDSCard("deathStar");
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(scn.GetLSCard("alderaan"));
        scn.MoveLocationToTable(scn.GetLSCard("dantooine"));
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.AttachCardsTo(deathStar, scn.GetDSCard("laser"));
        deathStar.setSystemOrbited(planetTitle);
        scn.MoveCardsToDSHand(scn.GetDSCard("ignition1"), scn.GetDSCard("ignition2"));
    }

    /** The Death Star moves on to orbit {@code planetTitle} (table arrangement between two shots). */
    static void orbit(VirtualTableScenario scn, String planetTitle) {
        scn.GetDSCard("deathStar").setSystemOrbited(planetTitle);
    }

    /** In Dark's control phase, Dark fires {@code ignitionKey} at the orbited planet with destiny 7: 7 + 2 - 0 = 9 &gt; 8, a hit. */
    static void blowAway(VirtualTableScenario scn, String ignitionKey, String planetKey) {
        var planet = scn.GetLSCard(planetKey);
        int reserve = scn.GetLSReserveDeckCount();
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(scn.GetDSCard(ignitionKey));
        scn.PassAllResponses();
        // A hit. GEMP makes Light lose no Force for blowing away either planet here (no sites of it on table).
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(reserve, scn.GetLSReserveDeckCount());
        assertTrue(planet.isBlownAway());
    }

    /** In Dark's control phase, Dark fires {@code ignitionKey} with destiny 6: 6 + 2 - 0 = 8, not more than 8, a miss. */
    static void miss(VirtualTableScenario scn, String ignitionKey, String planetKey) {
        var planet = scn.GetLSCard(planetKey);
        scn.PrepareDSDestiny(6);
        scn.DSPlayCard(scn.GetDSCard(ignitionKey));
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertFalse(planet.isBlownAway());
    }

    /** Skip to Dark's next control phase. */
    static void darkControl(VirtualTableScenario scn) {
        scn.SkipToDSTurn(Phase.CONTROL);
    }
}
