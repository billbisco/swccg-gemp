package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Prisoner Transfer From Cell Block 1138 (prisoner-transfer-from-cell-block-1138), Captives &amp; Creatures, 1 point, Dark Side.
 * Catalog wording: "An opponent releases a captive from a Death Star site."
 * The inverse row of I'm Here To Rescue You: the captive owner's opponent earns it. Changed by Bill 21 Dec 2026: any
 * Death Star site counts, whoever owns the site card (it was "your Death Star site").
 * Cards and table: see {@link RescueTable}.
 */
public class Achievement_prisoner_transfer_from_cell_block_1138_Tests {
    private static final String ID = "prisoner-transfer-from-cell-block-1138";

    @Test
    public void PrisonerTransferFromCellBlock1138CatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Prisoner Transfer From Cell Block 1138", row.name());
        assertEquals("An opponent releases a captive from a Death Star site.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SpyReleasesTheTrooperAtDarksDetentionBlockCorridorEarningItForDarkOnly() {
        var scn = RescueTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RescueTable.rescueAttempt(scn, "darkCorridor", "trooper");
        RescueTable.trooperRallies(scn);

        assertFalse(scn.GetLSCard("trooper").isCaptive());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FailedRescueCapturesTheSpyAndEarnsNothing() {
        var scn = RescueTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RescueTable.rescueAttempt(scn, "darkCorridor", "han");
        RescueTable.spyIsCaptured(scn);

        assertTrue(scn.GetLSCard("han").isCaptive());
        assertTrue(scn.GetLSCard("spy").isCaptive());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ReleaseAtLightsOwnDetentionBlockCorridorAlsoEarnsItForDark() {
        var scn = RescueTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RescueTable.rescueAttempt(scn, "lightCorridor", "trooper");
        RescueTable.trooperRallies(scn);

        assertFalse(scn.GetLSCard("trooper").isCaptive());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
