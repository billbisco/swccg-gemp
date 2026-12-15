package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Six Locations (six-locations), Force group, 5 points.
 * Catalog wording: "You Force drain at 6 different locations in one turn."
 */
public class Achievement_six_locations_Tests {
    private static final String ID = "six-locations";
    private static final String FIVE = "five-locations";
    private static final String MIRROR = "drained-at-six";

    @Test
    public void SixLocationsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Six Locations", row.name());
        assertEquals("You Force drain at 6 different locations in one turn.", row.description());
        assertEquals(5, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void SixDrainsInOneDarkTurnEarnIt() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrainsAtDistinctSites(scn, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(2, awards.Count(scn.DS, FIVE));
        awards.AssertEarned(scn.LS, MIRROR);
        awards.AssertNotEarned(scn.DS, MIRROR);
    }

    @Test
    public void SixDrainsInOneLightTurnEarnIt() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.lightDrainsAtDistinctSites(scn, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(2, awards.Count(scn.LS, FIVE));
        awards.AssertEarned(scn.DS, MIRROR);
    }

    @Test
    public void FiveDrainsInOneTurnDoNotEarnIt() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrainsAtDistinctSites(scn, 5);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
        awards.AssertEarned(scn.DS, FIVE);
    }
}
