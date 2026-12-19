package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Shady Past (shady-past), People, 3 points, Dark Side.
 * Catalog wording: "You have Labria at a Tatooine site and 3 or more of your other thieves, gamblers or information brokers at Tatooine sites."
 * <p>
 * Labria, the Tonnika Sisters and Reegesk wait at Tatooine: Marketplace; Klaatu (a gambler; deploys only on Tatooine)
 * is deployed there: Labria plus 3 other thieves, gamblers or information brokers at Tatooine sites.
 * Near misses: Labria herself is not one of the 3 (a spy, Garindan, is the third card); and with Labria at Cloud City:
 * Chasm Walkway the 3 at Tatooine do not earn it.
 */
public class Achievement_shady_past_Tests {
    private static final String ID = "shady-past";

    private static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("labria", "1_184");     // Labria
                    put("tonnika", "1_195");     // Tonnika Sisters: thief
                    put("reegesk", "2_102");     // Reegesk: thief
                    put("klaatu", "6_112");     // Klaatu: gambler
                    put("garindan", "1_177");     // Garindan: a spy only
                }});
    }

    @Test
    public void ShadyPastCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Shady Past", row.name());
        assertEquals("You have Labria at a Tatooine site and 3 or more of your other thieves, gamblers or information brokers at Tatooine sites.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void KlaatuJoinsLabriaAndTwoThievesOnTatooineEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("labria"), scn.GetDSCard("tonnika"), scn.GetDSCard("reegesk"));

        B07Table.darkDeploys(scn, scn.GetDSCard("klaatu"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LabriaDoesNotCountAsOneOfTheThree() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("labria"), scn.GetDSCard("tonnika"), scn.GetDSCard("reegesk"));

        B07Table.darkDeploys(scn, scn.GetDSCard("garindan"), site, 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LabriaAwayFromTatooineDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("labria"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("tonnika"), scn.GetDSCard("reegesk"));

        // Labria is at Cloud City: Chasm Walkway, not at a Tatooine site.
        B07Table.darkDeploys(scn, scn.GetDSCard("klaatu"), site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
