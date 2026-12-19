package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Laugh It Up, Fuzzball (laugh-it-up-fuzzball), People, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Wookiees on table."
 * <p>
 * The first cards wait at Dark's Tatooine: Marketplace (put there before the moment); the last one is deployed there from hand, which is when the board is checked.
 */
public class Achievement_laugh_it_up_fuzzball_Tests {
    private static final String ID = "laugh-it-up-fuzzball";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("wookiee1", "7_50"); // Wookiee
                    put("wookiee2", "7_50"); // Wookiee
                    put("yarua", "12_34"); // Yarua (Wookiee)
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("snoova", "10_48"); // Snoova (Wookiee)
                }});
    }

    @Test
    public void LaughItUpFuzzballCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Laugh It Up, Fuzzball", row.name());
        assertEquals("You have 3 or more Wookiees on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void YaruaAsTheThirdWookieeEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("wookiee1"), scn.GetLSCard("wookiee2"));
        awards.AssertNobodyEarned(ID);

        // 2 Wookiees on table; Yarua is the 3rd.
        B05Table.lightDeploys(scn, scn.GetLSCard("yarua"), marketplace, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoWookieesAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("wookiee1"), scn.GetLSCard("wookiee2"));
        awards.AssertNobodyEarned(ID);

        // 2 Wookiees; the 3rd character is a Rebel Trooper.
        B05Table.lightDeploys(scn, scn.GetLSCard("rebel"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoWookieesAndAnOpponentsWookieeDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("wookiee1"), scn.GetDSCard("snoova"));
        awards.AssertNobodyEarned(ID);

        // Light's Wookiee and Yarua make 2; Dark's Snoova is a Wookiee, but not Light's.
        B05Table.lightDeploys(scn, scn.GetLSCard("yarua"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }
}
