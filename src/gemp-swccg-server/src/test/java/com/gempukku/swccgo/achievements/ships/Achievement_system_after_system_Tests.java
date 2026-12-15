package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * System After System (system-after-system), Ships and places, 5 points, Generic.
 * Catalog wording: "You deploy 5 locations in one turn."
 * Five locations also earn Location, Location, Location (3 or more).
 */
public class Achievement_system_after_system_Tests {
    private static final String ID = "system-after-system";
    private static final String THREE = "location-location-location";

    @Test
    public void SystemAfterSystemCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("System After System", row.name());
        assertEquals("You deploy 5 locations in one turn.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightDeployingFiveSystemsInOneTurnEarnsItAndTheThreeRowForLightOnly() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.lightDeploys(scn, 5);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals("5", awards.Detail(scn.LS, ID));
        // Reported on the 3rd, 4th and 5th system.
        assertEquals(3, awards.Count(scn.LS, THREE));
    }

    @Test
    public void DarkDeployingFiveSystemsInOneTurnEarnsItForDarkOnly() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.darkDeploys(scn, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(3, awards.Count(scn.DS, THREE));
    }

    @Test
    public void FourSystemsInOneTurnEarnOnlyTheThreeRow() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.lightDeploys(scn, 4);

        awards.AssertNobodyEarned(ID);
        assertEquals(2, awards.Count(scn.LS, THREE));
    }
}
