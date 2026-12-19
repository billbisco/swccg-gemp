package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Cavalry (cavalry), Battle, 3 points, Generic.
 * Catalog wording: "You win a battle with 3 or more of your creature vehicles."
 * <p>
 * Battles at Tatooine: Marketplace without battle destiny. Light rides Kaadu (14_61, power 1) with a Rebel Trooper;
 * Dark rides two Banthas (1_307, power 1) and a Dewback (7_312, power 2) with a Stormtrooper.
 */
public class Achievement_cavalry_Tests {
    private static final String ID = "cavalry";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("kaadu1", "14_61");
                    put("kaadu2", "14_61");
                    put("kaadu3", "14_61");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("bantha1", "1_307");
                    put("bantha2", "1_307");
                    put("dewback", "7_312");
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void CavalryCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Cavalry", row.name());
        assertEquals("You win a battle with 3 or more of your creature vehicles.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeKaaduWinningEarnItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("kaadu1"), scn.GetLSCard("kaadu2"), scn.GetLSCard("kaadu3"),
                scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));

        // 1 + 1 + 1 + 1 = 4 against 1: Dark owes 3.
        B10Table.lightBattlesAndWins(scn, site, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoBanthasAndADewbackWinningEarnItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("bantha1"), scn.GetDSCard("bantha2"), scn.GetDSCard("dewback"),
                scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));

        // 1 + 1 + 2 + 1 = 5 against 1: Light owes 4.
        B10Table.darkBattlesAndWins(scn, site, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoKaaduWinningDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("kaadu1"), scn.GetLSCard("kaadu2"), scn.GetLSCard("rebel"),
                scn.GetDSCard("trooper"));

        // 1 + 1 + 1 = 3 against 1: Dark owes 2, with only 2 creature vehicles.
        B10Table.lightBattlesAndWins(scn, site, 2);

        awards.AssertNobodyEarned(ID);
    }
}
