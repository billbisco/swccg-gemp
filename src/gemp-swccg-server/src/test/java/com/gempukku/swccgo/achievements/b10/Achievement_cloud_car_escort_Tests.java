package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Cloud Car Escort (cloud-car-escort), Battle, 3 points, Generic.
 * Catalog wording: "You win a battle at a cloud sector with 2 or more of your cloud cars or Patrol Craft."
 * <p>
 * Battles at the cloud sector Bespin: Cloud City (5_165) without battle destiny. Combat Cloud Car (7_311) is power 3,
 * Cloud Car (5_88 / 5_178) power 2; each is power +1 at cloud sectors and has a permanent pilot.
 */
public class Achievement_cloud_car_escort_Tests {
    private static final String ID = "cloud-car-escort";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("car1", "5_88");
                    put("car2", "5_88");
                }},
                new HashMap<>() {{
                    put("sector", "5_165");
                    put("combat1", "7_311");
                    put("combat2", "7_311");
                    put("car", "5_178");
                }});
    }

    @Test
    public void CloudCarEscortCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Cloud Car Escort", row.name());
        assertEquals("You win a battle at a cloud sector with 2 or more of your cloud cars or Patrol Craft.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TwoCombatCloudCarsWinningEarnItForDarkOnly() {
        var scn = table();
        var sector = scn.GetDSCard("sector");
        scn.StartGame();
        scn.MoveLocationToTable(sector);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(sector, scn.GetDSCard("combat1"), scn.GetDSCard("combat2"), scn.GetLSCard("car1"));

        // (3 + 1) + (3 + 1) = 8 against 2 + 1 = 3: Light owes 5.
        B10Table.darkBattlesAndWins(scn, sector, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoCloudCarsWinningEarnItForLightOnly() {
        var scn = table();
        var sector = scn.GetDSCard("sector");
        scn.StartGame();
        scn.MoveLocationToTable(sector);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(sector, scn.GetLSCard("car1"), scn.GetLSCard("car2"), scn.GetDSCard("car"));

        // (2 + 1) + (2 + 1) = 6 against 3: Dark owes 3.
        B10Table.lightBattlesAndWins(scn, sector, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void OneCombatCloudCarWinningDoesNotEarnIt() {
        var scn = table();
        var sector = scn.GetDSCard("sector");
        scn.StartGame();
        scn.MoveLocationToTable(sector);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(sector, scn.GetDSCard("combat1"), scn.GetLSCard("car1"));

        // 3 + 1 = 4 against 3: Light owes 1.
        B10Table.darkBattlesAndWins(scn, sector, 1);

        awards.AssertNobodyEarned(ID);
    }
}
