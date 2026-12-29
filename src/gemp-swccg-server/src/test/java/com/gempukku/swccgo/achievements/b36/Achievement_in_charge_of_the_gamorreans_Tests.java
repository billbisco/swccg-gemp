package com.gempukku.swccgo.achievements.b36;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * In Charge Of The Gamorreans (in-charge-of-the-gamorreans), Species, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more Gamorreans on table."
 * Dark deploys three Gamorrean Guards (6_105) to Tatooine: Marketplace. Two do not earn it.
 */
public class Achievement_in_charge_of_the_gamorreans_Tests {
    private static final String ID = "in-charge-of-the-gamorreans";

    private static VirtualTableScenario table() {
        return B36Table.open(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("g1", "6_105");
                    put("g2", "6_105");
                    put("g3", "6_105");
                }});
    }

    @Test
    public void InChargeOfTheGamorreansCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("In Charge Of The Gamorreans", row.name());
        assertEquals("You have 3 or more Gamorreans on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThirdGamorreanDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("g1"), scn.GetDSCard("g2"));
        awards.AssertNobodyEarned(ID);

        // Gamorrean Guard deploys for 4.
        B36Table.darkDeploys(scn, scn.GetDSCard("g3"), site, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoGamorreansDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("g1"));

        B36Table.darkDeploys(scn, scn.GetDSCard("g2"), site, 4);

        awards.AssertNobodyEarned(ID);
    }
}
