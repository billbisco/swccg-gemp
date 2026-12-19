package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * Last Call (last-call), People, 1 point, Light Side. The inverse row of We Don't Serve Their Kind Here.
 * Catalog wording: "Your weapon or droid is lost to an opponent's Wuher."
 * <p>
 * Same table as {@link Achievement_we_dont_serve_their_kind_here_Tests}: Light's CZ-3 is at Wuher's site when Dark's
 * control phase begins.
 */
public class Achievement_last_call_Tests {
    private static final String ID = "last-call";

    @Test
    public void LastCallCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Last Call", row.name());
        assertEquals("Your weapon or droid is lost to an opponent's Wuher.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void DroidLostToWuherEarnsItForLightOnly() {
        var scn = Achievement_we_dont_serve_their_kind_here_Tests.table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("wuher"), scn.GetLSCard("cz3"), scn.GetDSCard("r1g4"));

        Achievement_we_dont_serve_their_kind_here_Tests.wuherLosesBothDroids(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarksOwnDroidLostToWuherEarnsItForNobody() {
        var scn = Achievement_we_dont_serve_their_kind_here_Tests.table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Light's droid is elsewhere; only Dark's R1-G4 is at Wuher's site.
        scn.MoveCardsToLocation(site, scn.GetDSCard("wuher"), scn.GetDSCard("r1g4"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("cz3"));

        Achievement_we_dont_serve_their_kind_here_Tests.wuherLosesDarksOwnDroid(scn);
        assertInZone(Zone.AT_LOCATION, scn.GetLSCard("cz3"));

        awards.AssertNobodyEarned(ID);
    }
}
