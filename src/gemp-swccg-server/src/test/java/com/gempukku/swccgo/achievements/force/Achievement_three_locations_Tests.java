package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Three Locations (three-locations), Force group, 1 point.
 * Catalog wording: "You Force drain at 3 different locations in one turn."
 */
public class Achievement_three_locations_Tests {
    private static final String ID = "three-locations";
    private static final String MIRROR = "drained-at-three";

    @Test
    public void ThreeLocationsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Three Locations", row.name());
        assertEquals("You Force drain at 3 different locations in one turn.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void ThreeDrainsInOneDarkTurnEarnIt() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrainsAtDistinctSites(scn, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, MIRROR);
        awards.AssertNotEarned(scn.DS, MIRROR);
    }

    @Test
    public void ThreeDrainsInOneLightTurnEarnIt() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.lightDrainsAtDistinctSites(scn, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, MIRROR);
    }

    @Test
    public void TwoDrainsInOneTurnEarnNothing() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrainsAtDistinctSites(scn, 2);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
    }

    /** Two drains, then one more on the next turn: the earlier turn does not carry over. */
    @Test
    public void DrainsFromThePreviousTurnDoNotCount() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrainsAtDistinctSites(scn, 0, 2, true);
        ForceDrains.darkDrainsAtDistinctSites(scn, 2, 1, false);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
    }
}
