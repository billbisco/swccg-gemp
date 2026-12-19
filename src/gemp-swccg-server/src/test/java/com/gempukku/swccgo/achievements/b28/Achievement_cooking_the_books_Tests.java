package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Cooking The Books (cooking-the-books), People, 3 points, Generic.
 * Catalog wording: "You have 2 or more accountants on table."
 * <p>
 * Light: Kebyc (Cloud City) waits at Cloud City: Chasm Walkway and Tessek (Jabba's Palace) is deployed. Dark: Mosep
 * (A New Hope) waits at Tatooine: Marketplace and Gailid (Jabba's Palace), "deploys free to same site as Mosep", joins him.
 */
public class Achievement_cooking_the_books_Tests {
    private static final String ID = "cooking-the-books";

    private static VirtualTableScenario table() {
        return B28Table.open(
                new HashMap<>() {{
                    put("kebyc", "5_4");        // Kebyc: accountant
                    put("tessek", "6_44");      // Tessek: accountant
                    put("rebel", "1_28");       // Rebel Trooper: not an accountant
                }},
                new HashMap<>() {{
                    put("mosep", "2_97");       // Mosep: accountant
                    put("gailid", "6_104");     // Gailid: accountant and tax collector
                    put("trooper", "1_194");    // Stormtrooper: not an accountant
                }});
    }

    @Test
    public void CookingTheBooksCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Cooking The Books", row.name());
        assertEquals("You have 2 or more accountants on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void GailidJoiningMosepEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("mosep"));

        B28Table.darkDeploys(scn, scn.GetDSCard("gailid"), marketplace, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TessekJoiningKebycEarnsItForLightOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("kebyc"));

        B28Table.lightDeploys(scn, scn.GetLSCard("tessek"), walkway, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void OneAccountantAndAStormtrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("mosep"));

        B28Table.darkDeploys(scn, scn.GetDSCard("trooper"), marketplace, 4);

        awards.AssertNobodyEarned(ID);
    }
}
