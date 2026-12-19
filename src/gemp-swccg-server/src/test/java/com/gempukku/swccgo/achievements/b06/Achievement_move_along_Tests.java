package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Move Along (move-along), People, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more sandtroopers on Tatooine."
 * <p>
 * Two Sandtroopers wait at Tatooine: Marketplace; a third sandtrooper is deployed there. Sandtrooper is non-unique.
 */
public class Achievement_move_along_Tests {
    private static final String ID = "move-along";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("sand1", "7_201");      // Sandtrooper
                    put("sand2", "7_201");
                    put("sand3", "7_201");
                    put("trooper", "1_194");    // Stormtrooper: no sandtrooper
                }});
    }

    @Test
    public void MoveAlongCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Move Along", row.name());
        assertEquals("You have 3 or more sandtroopers on Tatooine.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThirdSandtrooperDeployedToTatooineEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("sand1"), scn.GetDSCard("sand2"));

        B06Table.darkDeploys(scn, scn.GetDSCard("sand3"), marketplace, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoSandtroopersAndAStormtrooperOnTatooineDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("sand1"), scn.GetDSCard("sand2"));

        B06Table.darkDeploys(scn, scn.GetDSCard("trooper"), marketplace, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreeSandtroopersWithOneAwayFromTatooineDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // The third Sandtrooper is at Cloud City: Chasm Walkway.
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("sand3"));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("sand1"));

        B06Table.darkDeploys(scn, scn.GetDSCard("sand2"), marketplace, 3);

        awards.AssertNobodyEarned(ID);
    }
}
