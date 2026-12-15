package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Drained At Six (drained-at-six), Force group, 1 point.
 * Catalog wording: "An opponent Force drains you at 6 different locations in one turn."
 */
public class Achievement_drained_at_six_Tests {
    private static final String ID = "drained-at-six";
    private static final String FIVE = "drained-at-five";

    @Test
    public void DrainedAtSixCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Drained At Six", row.name());
        assertEquals("An opponent Force drains you at 6 different locations in one turn.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void OpponentDrainsAtSixSitesEarnsIt() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrainsAtDistinctSites(scn, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(2, awards.Count(scn.LS, FIVE));
    }

    @Test
    public void LightSideDrainingAtSixSitesEarnsItForDarkSide() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.lightDrainsAtDistinctSites(scn, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(2, awards.Count(scn.DS, FIVE));
    }

    @Test
    public void FiveSitesDoNotEarnIt() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrainsAtDistinctSites(scn, 5);

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, FIVE);
    }
}
