package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Collapsed (collapsed), Ships and places, 5 points, Generic.
 * Catalog wording: "Your Proton Bombs collapse an interior site."
 * Proton Bombs is a Dark Side weapon, so only Dark can earn it.
 */
public class Achievement_collapsed_Tests {
    private static final String ID = "collapsed";

    @Test
    public void CollapsedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Collapsed", row.name());
        assertEquals("Your Proton Bombs collapse an interior site.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ProtonBombsCollapsingTheCantinaEarnsItForDarkOnly() {
        var scn = ProtonBombsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 5, more than 4.
        ProtonBombsHarness.drainAndBomb(scn, 5);

        assertTrue(scn.GetLSCard("cantina").isCollapsed());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ProtonBombsDrawingFourEarnNothing() {
        var scn = ProtonBombsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 4, not more than 4.
        ProtonBombsHarness.drainAndBomb(scn, 4);

        assertFalse(scn.GetLSCard("cantina").isCollapsed());
        awards.AssertNobodyEarned(ID);
    }
}
