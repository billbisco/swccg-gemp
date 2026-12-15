package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Downed (downed), Ships and places, 1 point, Generic.
 * Catalog wording: "Your vehicle is crashed."
 * The mirror of Crashed: the crashed vehicle's owner earns it.
 */
public class Achievement_downed_Tests {
    private static final String ID = "downed";

    @Test
    public void DownedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Downed", row.name());
        assertEquals("Your vehicle is crashed.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightsLandspeederCrashedEarnsItForLightOnly() {
        var scn = CrashHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Crash Landing: destiny 4, more than 3.
        CrashHarness.darkPlaysCrashLanding(scn, 4);

        assertTrue(scn.GetLSCard("landspeeder").isCrashed());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarksTempestScoutCrashedEarnsItForDarkOnly() {
        var scn = CrashHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Ewok Catapult: 4 + 1 = 5, more than armor 4.
        CrashHarness.lightFiresTheCatapult(scn, 4);

        assertTrue(scn.GetDSCard("tempest").isCrashed());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheCatapultDrawingThreeEarnsNothing() {
        var scn = CrashHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // 3 + 1 = 4, not more than armor 4.
        CrashHarness.lightFiresTheCatapult(scn, 3);

        assertFalse(scn.GetDSCard("tempest").isCrashed());
        awards.AssertNobodyEarned(ID);
    }
}
