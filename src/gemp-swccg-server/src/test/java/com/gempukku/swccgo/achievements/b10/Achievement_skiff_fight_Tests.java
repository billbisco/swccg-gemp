package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Skiff Fight (skiff-fight), Battle, 3 points, Generic.
 * Catalog wording: "You win a battle at a site with 2 or more of your skiffs."
 * <p>
 * Battles at Tatooine: Marketplace without battle destiny. Dark's Skiffs (6_173, power 3) are driven by Mercenary
 * Pilots (112_13, power 2, add 2 to the power of anything they drive); Light's Skiffs (6_88) by Palace Raiders (112_5,
 * power 1, add 3 to the power of anything they drive). A Skiff is open, so its driver's own power counts too.
 */
public class Achievement_skiff_fight_Tests {
    private static final String ID = "skiff-fight";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("skiff1", "6_88");
                    put("skiff2", "6_88");
                    put("raider1", "112_5");
                    put("raider2", "112_5");
                    put("chewie", "2_3");     // Chewbacca, power 6
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("skiff1", "6_173");
                    put("skiff2", "6_173");
                    put("merc1", "112_13");
                    put("merc2", "112_13");
                    put("vader", "1_168");    // Darth Vader, power 6
                }});
    }

    @Test
    public void SkiffFightCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Skiff Fight", row.name());
        assertEquals("You win a battle at a site with 2 or more of your skiffs.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TwoDrivenSkiffsWinningEarnItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("skiff1"), scn.GetDSCard("skiff2"), scn.GetLSCard("chewie"));
        scn.BoardAsPilot(scn.GetDSCard("skiff1"), scn.GetDSCard("merc1"));
        scn.BoardAsPilot(scn.GetDSCard("skiff2"), scn.GetDSCard("merc2"));

        // (3 + 2 + 2) + (3 + 2 + 2) = 14 against Chewbacca's 6: Light owes 8.
        B10Table.darkBattlesAndWins(scn, site, 8);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoDrivenSkiffsWinningEarnItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("skiff1"), scn.GetLSCard("skiff2"), scn.GetDSCard("vader"));
        scn.BoardAsPilot(scn.GetLSCard("skiff1"), scn.GetLSCard("raider1"));
        scn.BoardAsPilot(scn.GetLSCard("skiff2"), scn.GetLSCard("raider2"));

        // (3 + 3 + 1) + (3 + 3 + 1) = 14 against Vader's 6: Dark owes 8.
        B10Table.lightBattlesAndWins(scn, site, 8);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void OneDrivenSkiffWinningDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("skiff1"), scn.GetLSCard("rebel"));
        scn.BoardAsPilot(scn.GetDSCard("skiff1"), scn.GetDSCard("merc1"));

        // 3 + 2 + 2 = 7 against 1: Light owes 6.
        B10Table.darkBattlesAndWins(scn, site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
