package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Location, Location, Location (location-location-location), Ships and places, 3 points, Generic.
 * Catalog wording: "You deploy 3 locations in one turn."
 * Counts are at least 3, so each location past the third reports it again.
 */
public class Achievement_location_location_location_Tests {
    private static final String ID = "location-location-location";

    @Test
    public void LocationLocationLocationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Location, Location, Location", row.name());
        assertEquals("You deploy 3 locations in one turn.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightDeployingThreeSystemsInOneTurnEarnsItForLightOnly() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.lightDeploys(scn, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals("3", awards.Detail(scn.LS, ID));
    }

    @Test
    public void DarkDeployingThreeSystemsInOneTurnEarnsItForDarkOnly() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.darkDeploys(scn, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoSystemsInOneTurnEarnNothing() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.lightDeploys(scn, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoSystemsThenOneMoreNextTurnEarnNothing() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.lightDeploys(scn, 2);
        // The count starts again on Light's next turn: Kessel alone is 1.
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        scn.DSPass();

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FiveSystemsInOneTurnReportItOnTheThirdFourthAndFifth() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.lightDeploys(scn, 5);

        assertEquals(3, awards.Count(scn.LS, ID));
        assertEquals("5", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }
}
