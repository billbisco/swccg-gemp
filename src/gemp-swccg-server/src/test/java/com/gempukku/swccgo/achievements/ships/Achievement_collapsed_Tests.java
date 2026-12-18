package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Collapsed (collapsed), Ships and places, 5 points, Generic.
 * Catalog wording: "You collapse a site."
 * Reworked by Bill on 17 Dec 2026 (was Proton Bombs only): any card that collapses a site earns it. The only cards
 * that collapse a site are Proton Bombs and Collapsing Corridor, both Dark, so only Dark can earn it.
 * Collapsing your own site counts too. Its inverse row is Cave-In (cave-in).
 */
public class Achievement_collapsed_Tests {
    private static final String ID = "collapsed";

    @Test
    public void CollapsedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Collapsed", row.name());
        assertEquals("You collapse a site.", row.description());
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

    @Test
    public void CollapsingCorridorCollapsingLightsEchoCorridorEarnsItForDarkOnly() {
        var scn = CollapsingCorridorHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3, more than the Snow Trench's marker number 2.
        CollapsingCorridorHarness.moveAndCollapse(scn, scn.GetLSCard("corridor"), 3);

        assertTrue(scn.GetLSCard("corridor").isCollapsed());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void CollapsingCorridorCollapsingDarksOwnCommandCenterStillEarnsIt() {
        var scn = CollapsingCorridorHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 5, more than 2. The War Room is Dark's own site: "You collapse a site" still holds.
        CollapsingCorridorHarness.moveAndCollapse(scn, scn.GetDSCard("commandcenter"), 5);

        assertTrue(scn.GetDSCard("commandcenter").isCollapsed());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void CollapsingCorridorDrawingTwoEarnsNothing() {
        var scn = CollapsingCorridorHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2, not more than the marker number 2.
        CollapsingCorridorHarness.moveAndCollapse(scn, scn.GetLSCard("corridor"), 2);

        assertFalse(scn.GetLSCard("corridor").isCollapsed());
        awards.AssertNobodyEarned(ID);
    }
}
