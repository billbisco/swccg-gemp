package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Hired Driver (hired-driver), Battle, 3 points, Generic.
 * Catalog wording: "Your Palace Raider or Mercenary Pilot drives a transport vehicle in a battle you win."
 * <p>
 * Battles at Tatooine: Marketplace without battle destiny. Light's Skiff (6_88, power 3) is driven by a Palace Raider
 * (112_5, power 1, adds 3 to the power of anything he drives); Dark's Skiff (6_173) by a Mercenary Pilot (112_13,
 * power 2, adds 2). A Skiff is open, so the characters aboard add their own power. For the near miss Han Solo (1_11,
 * power 3; his bonus is for what he pilots, not a transport he drives) drives and the Palace Raider rides as a passenger.
 */
public class Achievement_hired_driver_Tests {
    private static final String ID = "hired-driver";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("skiff", "6_88");
                    put("raider", "112_5");
                    put("han", "1_11");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("skiff", "6_173");
                    put("merc", "112_13");
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void HiredDriverCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hired Driver", row.name());
        assertEquals("Your Palace Raider or Mercenary Pilot drives a transport vehicle in a battle you win.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void PalaceRaiderDrivingASkiffInAWinEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("skiff"), scn.GetDSCard("trooper"));
        scn.BoardAsPilot(scn.GetLSCard("skiff"), scn.GetLSCard("raider"));

        // 3 + 3 + 1 = 7 against 1: Dark owes 6.
        B10Table.lightBattlesAndWins(scn, site, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void MercenaryPilotDrivingASkiffInAWinEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("skiff"), scn.GetLSCard("rebel"));
        scn.BoardAsPilot(scn.GetDSCard("skiff"), scn.GetDSCard("merc"));

        // 3 + 2 + 2 = 7 against 1: Light owes 6.
        B10Table.darkBattlesAndWins(scn, site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PalaceRaiderRidingAsAPassengerDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("skiff"), scn.GetDSCard("trooper"));
        scn.BoardAsPilot(scn.GetLSCard("skiff"), scn.GetLSCard("han"));
        scn.BoardAsPassenger(scn.GetLSCard("skiff"), scn.GetLSCard("raider"));

        // Han drives: Skiff 3 + Han 3 + Palace Raider 1 = 7 against 1, Dark owes 6.
        B10Table.lightBattlesAndWins(scn, site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
