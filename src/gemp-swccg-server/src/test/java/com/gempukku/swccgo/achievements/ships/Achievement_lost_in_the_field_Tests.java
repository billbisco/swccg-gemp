package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Lost In The Field (lost-in-the-field), Ships and places, 1 point, Generic.
 * Catalog wording: "Your starship is lost to asteroid destiny."
 * The mirror of They Do Not Concern Me: the starship's owner earns it.
 */
public class Achievement_lost_in_the_field_Tests {
    private static final String ID = "lost-in-the-field";

    @Test
    public void LostInTheFieldCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Lost In The Field", row.name());
        assertEquals("Your starship is lost to asteroid destiny.", row.description());
        assertEquals(1, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightsYwingLostToAsteroidDestinyEarnsItForLightOnly() {
        var scn = AsteroidHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 4, more than the Y-wing's maneuver 3.
        AsteroidHarness.darkDrawsAgainstTheYwing(scn, 4);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("ywing").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarksTIELostToAsteroidDestinyEarnsItForDarkOnly() {
        var scn = AsteroidHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3, more than the TIE's maneuver 2.
        AsteroidHarness.lightDrawsAgainstTheTie(scn, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AnAsteroidDestinyEqualToManeuverEarnsNothing() {
        var scn = AsteroidHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2, not more than the TIE's maneuver 2.
        AsteroidHarness.lightDrawsAgainstTheTie(scn, 2);

        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("tie").getZone());
        awards.AssertNobodyEarned(ID);
    }
}
