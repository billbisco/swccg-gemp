package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Cave-In (cave-in), Ships and places, 1 point, Generic.
 * Catalog wording: "Your site is collapsed."
 * The inverse row of Collapsed (Bill, 17 Dec 2026): the owner of a site an opponent collapses earns it, whichever
 * card did it. Collapsing your own site does not earn it. Only Dark cards collapse sites (Proton Bombs, Collapsing
 * Corridor), so in practice Light earns it.
 */
public class Achievement_cave_in_Tests {
    private static final String ID = "cave-in";

    @Test
    public void CaveInCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Cave-In", row.name());
        assertEquals("Your site is collapsed.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ProtonBombsCollapsingLightsCantinaEarnsItForLightOnly() {
        var scn = ProtonBombsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 5, more than 4.
        ProtonBombsHarness.drainAndBomb(scn, 5);

        assertTrue(scn.GetLSCard("cantina").isCollapsed());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void CollapsingCorridorCollapsingLightsEchoCorridorEarnsItForLightOnly() {
        var scn = CollapsingCorridorHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3, more than the Snow Trench's marker number 2.
        CollapsingCorridorHarness.moveAndCollapse(scn, scn.GetLSCard("corridor"), 3);

        assertTrue(scn.GetLSCard("corridor").isCollapsed());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkCollapsingItsOwnCommandCenterEarnsNothing() {
        var scn = CollapsingCorridorHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 5, more than 2: Dark collapses its own War Room. No opponent did it, so no Cave-In.
        CollapsingCorridorHarness.moveAndCollapse(scn, scn.GetDSCard("commandcenter"), 5);

        assertTrue(scn.GetDSCard("commandcenter").isCollapsed());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ProtonBombsDrawingFourEarnNothing() {
        var scn = ProtonBombsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 4, not more than 4: the Cantina stands.
        ProtonBombsHarness.drainAndBomb(scn, 4);

        assertFalse(scn.GetLSCard("cantina").isCollapsed());
        awards.AssertNobodyEarned(ID);
    }
}
