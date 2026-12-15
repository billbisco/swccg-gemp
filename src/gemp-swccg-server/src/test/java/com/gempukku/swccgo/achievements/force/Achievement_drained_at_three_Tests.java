package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Drained At Three (drained-at-three), Force group, 1 point.
 * Catalog wording: "An opponent Force drains you at 3 different locations in one turn."
 */
public class Achievement_drained_at_three_Tests {
    private static final String ID = "drained-at-three";
    private static final String DRAINER = "three-locations";

    @Test
    public void DrainedAtThreeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Drained At Three", row.name());
        assertEquals("An opponent Force drains you at 3 different locations in one turn.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void OpponentDrainsAtThreeSitesEarnsItForTheVictim() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrainsAtDistinctSites(scn, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, DRAINER);
    }

    @Test
    public void LightSideDrainingAtThreeSitesEarnsItForDarkSide() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.lightDrainsAtDistinctSites(scn, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, DRAINER);
    }

    @Test
    public void TwoSitesDoNotEarnIt() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrainsAtDistinctSites(scn, 2);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(DRAINER);
    }
}
