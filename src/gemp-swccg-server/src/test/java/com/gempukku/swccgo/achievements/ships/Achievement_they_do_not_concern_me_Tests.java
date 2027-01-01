package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * They Do Not Concern Me (they-do-not-concern-me), Ships and places, 3 points, Generic.
 * Catalog wording: "An opponent's starship is lost to asteroid destiny."
 * The player who drew the asteroid destiny earns it.
 */
public class Achievement_they_do_not_concern_me_Tests {
    private static final String ID = "they-do-not-concern-me";

    @Test
    public void TheyDoNotConcernMeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("They Do Not Concern Me", row.name());
        assertEquals("An opponent's starship is lost to asteroid destiny.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TheYwingLostToDarksAsteroidDestinyEarnsItForDarkOnly() {
        var scn = AsteroidHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 4, more than the Y-wing's maneuver 3.
        AsteroidHarness.darkDrawsAgainstTheYwing(scn, 4);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("ywing").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheTIELostToLightsAsteroidDestinyEarnsItForLightOnly() {
        var scn = AsteroidHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3, more than the TIE's maneuver 2.
        AsteroidHarness.lightDrawsAgainstTheTie(scn, 3);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("tie").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnAsteroidDestinyEqualToManeuverEarnsNothing() {
        var scn = AsteroidHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3, not more than maneuver 3.
        AsteroidHarness.darkDrawsAgainstTheYwing(scn, 3);

        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("ywing").getZone());
        awards.AssertNobodyEarned(ID);
    }
}
