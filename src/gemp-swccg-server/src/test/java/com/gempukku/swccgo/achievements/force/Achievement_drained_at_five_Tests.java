package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Drained At Five (drained-at-five), Force group, 1 point.
 * Catalog wording: "An opponent Force drains you at 5 different locations in one turn."
 */
public class Achievement_drained_at_five_Tests {
    private static final String ID = "drained-at-five";
    private static final String THREE = "drained-at-three";

    @Test
    public void DrainedAtFiveCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Drained At Five", row.name());
        assertEquals("An opponent Force drains you at 5 different locations in one turn.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void OpponentDrainsAtFiveSitesEarnsItAndDrainedAtThree() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrainsAtDistinctSites(scn, 5);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(3, awards.Count(scn.LS, THREE));
    }

    @Test
    public void LightSideDrainingAtFiveSitesEarnsItForDarkSide() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.lightDrainsAtDistinctSites(scn, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(3, awards.Count(scn.DS, THREE));
    }

    @Test
    public void FourSitesDoNotEarnIt() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrainsAtDistinctSites(scn, 4);

        awards.AssertNobodyEarned(ID);
        assertEquals(2, awards.Count(scn.LS, THREE));
    }
}
