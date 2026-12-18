package com.gempukku.swccgo.achievements.b13;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Scythe Squadron (scythe-squadron), Ships and places, 3 points, Dark Side.
 * Scythe 3 (9_170), piloted by Lieutenant Hebsly (9_112) and carrying an SFS L-s7.2 TIE Cannon (9_181), shares
 * Kashyyyk (2_64) with Light's X-wing (1_146). In Dark's move phase Scythe 3 fires the cannon (its once-per-move-phase
 * text; 'hit' targets are lost); a weapon destiny of 5 beats the X-wing's defense value (maneuver 4), so the X-wing is lost.
 * Near miss: a weapon destiny of 1 misses and the X-wing stays.
 */
public class Achievement_scythe_squadron_Tests {
    private static final String ID = "scythe-squadron";

    private static VirtualTableScenario ready() {
        var scn = TieHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146"),
                Map.of("scythe3", "9_170", "hebsly", "9_112", "cannon", "9_181"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"), scn.GetDSCard("scythe3"));
        scn.BoardAsPilot(scn.GetDSCard("scythe3"), scn.GetDSCard("hebsly"));
        scn.AttachCardsTo(scn.GetDSCard("scythe3"), scn.GetDSCard("cannon"));
        return scn;
    }

    /** In Dark's move phase Scythe 3 fires the cannon (1 Force) at the X-wing with the given weapon destiny. */
    private static void scytheFiresInTheMovePhase(VirtualTableScenario scn, int destiny) {
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSActivateForceCheat(2);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("scythe3"), "Fire");
        scn.DSExpectDecision("Choose starship weapon to fire");
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        // The X-wing is the only target, so the game picks it; both players pass every response to the shot.
        scn.LSExpectDecision("Use 1 Force - Optional responses");
        scn.PassAllResponses();
    }

    @Test
    public void ScytheSquadronCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Scythe Squadron", row.name());
        assertEquals("Your Scythe 1 or Scythe 3 makes an opponent's starship lost by firing during your move phase.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
    @Test
    public void Scythe3ShootingDownTheXwingInTheMovePhaseEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Weapon destiny 5 > the X-wing's defense value 4: hit, and Scythe 3's hits are lost.
        scytheFiresInTheMovePhase(scn, 5);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("xwing").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AMissEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Weapon destiny 1 is not more than the X-wing's defense value 4: no hit.
        scytheFiresInTheMovePhase(scn, 1);

        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("xwing").getZone());
        awards.AssertNobodyEarned(ID);
    }
}
