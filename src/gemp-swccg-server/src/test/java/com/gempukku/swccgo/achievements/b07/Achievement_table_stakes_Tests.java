package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Table Stakes (table-stakes), People, 3 points, Generic.
 * Catalog wording: "You have 3 or more gamblers on table."
 * <p>
 * Two gamblers are on table; the third is deployed. Light: three Devaronians at Cloud City: Chasm Walkway. Dark:
 * Klaatu, Thul Fain and Vedain at Tatooine: Marketplace.
 * Near miss: Light has 2 Devaronians and deploys a Chadra-Fan (a thief, not a gambler); Dark's Klaatu does not count for Light.
 */
public class Achievement_table_stakes_Tests {
    private static final String ID = "table-stakes";

    private static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>() {{
                    put("dev1", "6_10");     // Devaronian
                    put("dev2", "6_10");
                    put("dev3", "6_10");
                    put("chadra", "6_9");     // Chadra-Fan: a thief
                }},
                new HashMap<>() {{
                    put("klaatu", "6_112");     // Klaatu
                    put("thul", "6_125");     // Thul Fain
                    put("vedain", "6_127");     // Vedain
                }});
    }

    @Test
    public void TableStakesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Table Stakes", row.name());
        assertEquals("You have 3 or more gamblers on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThirdDevaronianDeployedEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("dev1"), scn.GetLSCard("dev2"));

        B07Table.lightDeploys(scn, scn.GetLSCard("dev3"), site, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThirdDarkGamblerDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("klaatu"), scn.GetDSCard("thul"));

        B07Table.darkDeploys(scn, scn.GetDSCard("vedain"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoGamblersAndAnOpponentsGamblerDoNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("klaatu"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("dev1"), scn.GetLSCard("dev2"));

        B07Table.lightDeploys(scn, scn.GetLSCard("chadra"), site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
