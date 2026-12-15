package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * They Built It (they-built-it), Ships and places, 1 point, Generic.
 * Catalog wording: "An opponent deploys 3 or more locations in one turn."
 * The mirror of Location, Location, Location: the player watching earns it.
 */
public class Achievement_they_built_it_Tests {
    private static final String ID = "they-built-it";

    @Test
    public void TheyBuiltItCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("They Built It", row.name());
        assertEquals("An opponent deploys 3 or more locations in one turn.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightDeployingThreeSystemsEarnsItForDarkOnly() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.lightDeploys(scn, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DarkDeployingThreeSystemsEarnsItForLightOnly() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.darkDeploys(scn, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnOpponentDeployingTwoSystemsEarnsNothing() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.lightDeploys(scn, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FiveSystemsReportItOnTheThirdFourthAndFifth() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.lightDeploys(scn, 5);

        assertEquals(3, awards.Count(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }
}
