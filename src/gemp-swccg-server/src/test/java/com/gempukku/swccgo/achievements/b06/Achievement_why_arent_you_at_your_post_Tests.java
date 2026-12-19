package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Why Aren't You At Your Post? (why-arent-you-at-your-post), People, 3 points, Dark Side.
 * Catalog wording: "You win a battle on the Death Star in which 3 or more of your Death Star troopers take part."
 * <p>
 * Death Star Troopers battle a Rebel Trooper at Death Star: Docking Bay 327. Death Star Trooper is non-unique.
 * Nobody draws battle destiny.
 */
public class Achievement_why_arent_you_at_your_post_Tests {
    private static final String ID = "why-arent-you-at-your-post";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("bay", "1_285");        // Death Star: Docking Bay 327 (Dark)
                    put("dst1", "1_170");       // Death Star Trooper
                    put("dst2", "1_170");
                    put("dst3", "1_170");
                    put("trooper", "1_194");    // Stormtrooper: no Death Star trooper
                }});
    }

    @Test
    public void WhyArentYouAtYourPostCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Why Aren't You At Your Post?", row.name());
        assertEquals("You win a battle on the Death Star in which 3 or more of your Death Star troopers take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThreeDeathStarTroopersWinningOnTheDeathStarEarnItForDarkOnly() {
        var scn = table();
        var bay = scn.GetDSCard("bay");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, scn.GetDSCard("dst1"), scn.GetDSCard("dst2"), scn.GetDSCard("dst3"), scn.GetLSCard("rebel"));

        // Death Star Troopers 2 + 2 + 2 = 6 against 1.
        B06Table.darkBattlesAndWins(scn, bay, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoDeathStarTroopersAndAStormtrooperDoNotEarnIt() {
        var scn = table();
        var bay = scn.GetDSCard("bay");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, scn.GetDSCard("dst1"), scn.GetDSCard("dst2"), scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));

        // 2 + 2 + 1 = 5 against 1.
        B06Table.darkBattlesAndWins(scn, bay, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreeDeathStarTroopersWinningOnTatooineDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("dst1"), scn.GetDSCard("dst2"), scn.GetDSCard("dst3"), scn.GetLSCard("rebel"));

        // Away from the Death Star each Death Star Trooper is power -1: 1 + 1 + 1 = 3 against 1.
        B06Table.darkBattlesAndWins(scn, marketplace, 2);

        awards.AssertNobodyEarned(ID);
    }
}
