package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Close The Blast Doors! (close-the-blast-doors), Plays, 3 points, Dark Side.
 * Catalog wording: "Your Full Scale Alert blocks an opponent's movement for the rest of the turn."
 * <p>
 * Full Scale Alert: use 2 Force, draw destiny; if destiny &lt; the number of Stormtroopers on table, all opponent's
 * movement is blocked for the rest of the turn. Three Stormtroopers are on table.
 */
public class Achievement_close_the_blast_doors_Tests {
    private static final String ID = "close-the-blast-doors";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("trooper1", "1_194");   // Stormtrooper
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                    put("alert", "1_246");      // Full Scale Alert
                    put("chamber", "5_166");    // Cloud City: Carbonite Chamber
                }});
    }

    @Test
    public void CloseTheBlastDoorsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Close The Blast Doors!", row.name());
        assertEquals("Your Full Scale Alert blocks an opponent's movement for the rest of the turn.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void FullScaleAlertBlockingMovementEarnsItForDarkOnly() {
        var scn = table();
        var awards = start(scn);

        playFullScaleAlert(scn, 2);
        // Destiny 2 < 3 Stormtroopers: Light's Rebel Trooper may not move this turn.
        assertFalse(scn.LSMoveAvailable(scn.GetLSCard("rebel")));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FullScaleAlertFailingItsDestinyDoesNotEarnIt() {
        var scn = table();
        var awards = start(scn);

        playFullScaleAlert(scn, 3);
        // Destiny 3 is not < 3 Stormtroopers: nothing is blocked.
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("rebel")));

        awards.AssertNobodyEarned(ID);
    }

    /** Three Stormtroopers at the Marketplace; Light's Rebel Trooper at Chasm Walkway, next to the Carbonite Chamber. */
    private static AchievementRecorder start(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSStartingLocation(), scn.GetDSCard("chamber")));
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"), scn.GetDSCard("trooper3"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rebel"));
        return awards;
    }

    /** Light's turn: Dark plays Full Scale Alert at the start of Light's move phase with {@code destiny} on top. */
    private static void playFullScaleAlert(VirtualTableScenario scn, int destiny) {
        var alert = scn.GetDSCard("alert");
        scn.MoveCardsToDSHand(alert);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.DSActivateForceCheat(2);
        scn.LSActivateForceCheat(2);
        scn.PrepareDSDestiny(destiny);
        scn.LSPass();
        scn.DSPlayCard(alert);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSMovePhaseActions());
    }
}
