package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Five Locations (five-locations), Force group, 3 points.
 * Catalog wording: "You Force drain at 5 different locations in one turn."
 */
public class Achievement_five_locations_Tests {
    private static final String ID = "five-locations";
    private static final String THREE = "three-locations";
    private static final String MIRROR = "drained-at-five";

    @Test
    public void FiveLocationsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Five Locations", row.name());
        assertEquals("You Force drain at 5 different locations in one turn.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void FiveDrainsInOneDarkTurnEarnItAndThreeLocations() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrainsAtDistinctSites(scn, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        // Reported again on the 4th and 5th drains, so Three Locations is recorded 3 times.
        assertEquals(3, awards.Count(scn.DS, THREE));
        awards.AssertEarned(scn.LS, MIRROR);
        awards.AssertNotEarned(scn.DS, MIRROR);
    }

    @Test
    public void FiveDrainsInOneLightTurnEarnItAndThreeLocations() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.lightDrainsAtDistinctSites(scn, 5);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(3, awards.Count(scn.LS, THREE));
        awards.AssertEarned(scn.DS, MIRROR);
    }

    @Test
    public void FourDrainsInOneTurnDoNotEarnIt() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrainsAtDistinctSites(scn, 4);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
        assertEquals(2, awards.Count(scn.DS, THREE));
    }
}
