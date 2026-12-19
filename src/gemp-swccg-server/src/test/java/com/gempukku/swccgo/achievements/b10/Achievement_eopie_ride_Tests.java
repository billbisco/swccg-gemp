package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Eopie Ride (eopie-ride), Battle, 3 points, Light Side.
 * Catalog wording: "You win a battle with Amidala riding an Eopie."
 * <p>
 * Battles at Tatooine: Marketplace without battle destiny. Light's Eopie (11_48, power 1) carries Queen Amidala
 * (14_25, power 3) as its 'rider' (an open vehicle: the rider's power counts); a Rebel Trooper (power 1) walks beside
 * it. For the near miss Luke Skywalker (1_19, power 3) rides.
 */
public class Achievement_eopie_ride_Tests {
    private static final String ID = "eopie-ride";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("eopie", "11_48");
                    put("amidala", "14_25");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void EopieRideCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Eopie Ride", row.name());
        assertEquals("You win a battle with Amidala riding an Eopie.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void AmidalaRidingAnEopieInAWinEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("eopie"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        scn.BoardAsPassenger(scn.GetLSCard("eopie"), scn.GetLSCard("amidala"));

        // Eopie 1 + Amidala 3 + Rebel Trooper 1 = 5 against 1: Dark owes 4.
        B10Table.lightBattlesAndWins(scn, site, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LukeRidingAnEopieInAWinDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("eopie"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        scn.BoardAsPassenger(scn.GetLSCard("eopie"), scn.GetLSCard("luke"));

        // Eopie 1 + Luke 3 + Rebel Trooper 1 = 5 against 1: Dark owes 4.
        B10Table.lightBattlesAndWins(scn, site, 4);

        awards.AssertNobodyEarned(ID);
    }
}
