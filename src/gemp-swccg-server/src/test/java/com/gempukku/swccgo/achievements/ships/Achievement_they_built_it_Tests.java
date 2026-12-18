package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/**
 * They Built It (they-built-it), Ships and places, 1 point, Generic.
 * Catalog wording: "An opponent deploys 3 or more locations in one turn."
 * <p>
 * <b>Retired</b> (Bill, 18 Dec 2026): dropped as an inverse row with no signature card. The catalog keeps the row
 * flagged {@code "retired": true} so awards stored before then still show; these tests prove the moment no longer earns it.
 * The mirror of Location, Location, Location: the player watching used to earn it.
 */
public class Achievement_they_built_it_Tests {
    private static final String ACHIEVER = "location-location-location";
    private static final String ID = "they-built-it";

    @Test
    public void TheyBuiltItCatalogRowIsRetired() {
        var row = AchievementCatalog.allEntries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("They Built It", row.name());
        assertEquals("An opponent deploys 3 or more locations in one turn.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
        assertTrue(row.retired());
        assertFalse(AchievementCatalog.ids().contains(ID));
        assertTrue(AchievementCatalog.entries().stream().noneMatch(e -> e.id().equals(ID)));
    }

    @Test
    public void LightDeployingThreeSystemsNoLongerEarnsItForDark() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.lightDeploys(scn, 3);

        awards.AssertNobodyEarned(ID);
        // The achiever row it mirrored is unchanged.
        awards.AssertEarned(scn.LS, ACHIEVER);
    }

    @Test
    public void DarkDeployingThreeSystemsNoLongerEarnsItForLight() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.darkDeploys(scn, 3);

        awards.AssertNobodyEarned(ID);
        // The achiever row it mirrored is unchanged.
        awards.AssertEarned(scn.DS, ACHIEVER);
    }

    @Test
    public void AnOpponentDeployingTwoSystemsEarnsNothing() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.lightDeploys(scn, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FiveSystemsNoLongerReportIt() {
        var scn = LocationsHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        LocationsHarness.lightDeploys(scn, 5);

        awards.AssertNobodyEarned(ID);
    }
}
