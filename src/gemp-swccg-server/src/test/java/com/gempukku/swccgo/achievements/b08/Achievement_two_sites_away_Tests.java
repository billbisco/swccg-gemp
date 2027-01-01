package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Two Sites Away (two-sites-away), Battle, 5 points, Dark Side.
 * Catalog wording: "Your AT-AT Cannon with Electro-Rangefinder hits a target 2 sites away."
 * <p>
 * Setup and steps: {@link CannonHarness}. The cannon carries Electro-Rangefinder in both tests; Blizzard 2 waits at
 * the Defensive Perimeter (2 sites from the battle at the Ice Plains) or at North Ridge (adjacent, 1 site).
 */
public class Achievement_two_sites_away_Tests {
    private static final String ID = "two-sites-away";

    @Test
    public void TwoSitesAwayCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Two Sites Away", row.name());
        assertEquals("Your AT-AT Cannon with Electro-Rangefinder hits a target 2 sites away.", row.description());
        assertEquals(5, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void AHitTwoSitesAwayEarnsItForDarkOnly() {
        var scn = CannonHarness.scenario();
        CannonHarness.setUp(scn, "perimeter", true);
        assertEquals(2, CannonHarness.distance(scn));
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3 + 1 for a character = 4 > defense value 1.
        CannonHarness.darkFiresTheCannon(scn, 3);

        assertTrue(scn.GetLSCard("trooper").isHit());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.DS, "out-of-the-sky");
    }

    @Test
    public void AHitAtTheAdjacentSiteEarnsNothing() {
        var scn = CannonHarness.scenario();
        CannonHarness.setUp(scn, "ridge", true);
        assertEquals(1, CannonHarness.distance(scn));
        var awards = AchievementRecorder.attach(scn);

        CannonHarness.darkFiresTheCannon(scn, 3);

        assertTrue(scn.GetLSCard("trooper").isHit());
        awards.AssertNobodyEarned(ID);
    }
}
