package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * I'm Here To Rescue You (im-here-to-rescue-you), People group, 3 points, Light Side.
 * Catalog wording: "You release a captive from a Death Star site."
 * Any release counts; the site may be either player's. Cards and table: see {@link RescueTable}.
 */
public class Achievement_im_here_to_rescue_you_Tests {
    private static final String ID = "im-here-to-rescue-you";

    @Test
    public void IMHereToRescueYouCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I'm Here To Rescue You", row.name());
        assertEquals("You release a captive from a Death Star site.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SpyReleasesTheTrooperAtDarksDetentionBlockCorridorEarningItForLightOnly() {
        var scn = RescueTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RescueTable.rescueAttempt(scn, "darkCorridor", "trooper");
        RescueTable.trooperRallies(scn);

        assertFalse(scn.GetLSCard("trooper").isCaptive());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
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
    public void ReleaseAtLightsOwnDetentionBlockCorridorAlsoEarnsItForLight() {
        var scn = RescueTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RescueTable.rescueAttempt(scn, "lightCorridor", "trooper");
        RescueTable.trooperRallies(scn);

        assertFalse(scn.GetLSCard("trooper").isCaptive());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
