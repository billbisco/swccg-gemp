package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Crashed (crashed), Ships and places, 3 points, Generic.
 * Catalog wording: "You crash an opponent's vehicle."
 */
public class Achievement_crashed_Tests {
    private static final String ID = "crashed";

    @Test
    public void CrashedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Crashed", row.name());
        assertEquals("You crash an opponent's vehicle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void CrashLandingCrashingTheLandspeederEarnsItForDarkOnly() {
        var scn = CrashHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 4, more than 3.
        CrashHarness.darkPlaysCrashLanding(scn, 4);

        assertTrue(scn.GetLSCard("landspeeder").isCrashed());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheEwokCatapultCrashingTempestScoutEarnsItForLightOnly() {
        var scn = CrashHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // 4 + 1 Ewok = 5, more than armor 4.
        CrashHarness.lightFiresTheCatapult(scn, 4);

        assertTrue(scn.GetDSCard("tempest").isCrashed());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void CrashLandingDrawingThreeEarnsNothing() {
        var scn = CrashHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3, not more than 3.
        CrashHarness.darkPlaysCrashLanding(scn, 3);

        assertFalse(scn.GetLSCard("landspeeder").isCrashed());
        awards.AssertNobodyEarned(ID);
    }
}
