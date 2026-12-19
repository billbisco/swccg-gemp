package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Out Of The Sky (out-of-the-sky), Battle, 3 points, Dark Side.
 * Catalog wording: "Your AT-AT Cannon hits a target."
 * <p>
 * Setup and steps: {@link CannonHarness}. Blizzard 2 waits at North Ridge, adjacent to the battle at the Ice Plains.
 */
public class Achievement_out_of_the_sky_Tests {
    private static final String ID = "out-of-the-sky";

    @Test
    public void OutOfTheSkyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Out Of The Sky", row.name());
        assertEquals("Your AT-AT Cannon hits a target.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TheCannonHittingTheRebelTrooperEarnsItForDarkOnly() {
        var scn = CannonHarness.scenario();
        CannonHarness.setUp(scn, "ridge", false);
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3 + 1 for a character = 4 > defense value 1.
        CannonHarness.darkFiresTheCannon(scn, 3);

        assertTrue(scn.GetLSCard("trooper").isHit());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheCannonMissingEarnsNothing() {
        var scn = CannonHarness.scenario();
        CannonHarness.setUp(scn, "ridge", false);
        var awards = AchievementRecorder.attach(scn);

        // Destiny 0 + 1 = 1, not more than defense value 1.
        CannonHarness.darkFiresTheCannon(scn, 0);

        assertFalse(scn.GetLSCard("trooper").isHit());
        awards.AssertNobodyEarned(ID);
    }
}
