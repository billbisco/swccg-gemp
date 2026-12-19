package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Double Agents (double-agents), People, 3 points, Generic.
 * Catalog wording: "You have 3 or more spies on table."
 * <p>
 * Two spies are on table; the third is deployed. Light: three Bothan Spies at Cloud City: Chasm Walkway. Dark:
 * Garindan, Fozec and J'Quille at Tatooine: Marketplace.
 * Near miss: Light has 2 Bothan Spies and deploys a Devaronian (no spy); Dark's Garindan does not count for Light.
 */
public class Achievement_double_agents_Tests {
    private static final String ID = "double-agents";

    private static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>() {{
                    put("bothan1", "7_5");     // Bothan Spy
                    put("bothan2", "7_5");
                    put("bothan3", "7_5");
                    put("dev", "6_10");     // Devaronian: not a spy
                }},
                new HashMap<>() {{
                    put("garindan", "1_177");     // Garindan
                    put("fozec", "6_103");     // Fozec
                    put("jquille", "6_110");     // J'Quille
                }});
    }

    @Test
    public void DoubleAgentsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Double Agents", row.name());
        assertEquals("You have 3 or more spies on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThirdBothanSpyDeployedEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("bothan1"), scn.GetLSCard("bothan2"));

        B07Table.lightDeploys(scn, scn.GetLSCard("bothan3"), site, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThirdDarkSpyDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("garindan"), scn.GetDSCard("fozec"));

        B07Table.darkDeploys(scn, scn.GetDSCard("jquille"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoSpiesAndAnOpponentsSpyDoNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("garindan"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("bothan1"), scn.GetLSCard("bothan2"));

        B07Table.lightDeploys(scn, scn.GetLSCard("dev"), site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
