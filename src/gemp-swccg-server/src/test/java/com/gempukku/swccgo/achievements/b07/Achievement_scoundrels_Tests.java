package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Scoundrels (scoundrels), People, 3 points, Generic.
 * Catalog wording: "You have 3 or more smugglers at the same site."
 * <p>
 * Two smugglers wait at a site; the third is deployed there. Light: Han Solo, Chewbacca and a Corellian at Cloud City:
 * Chasm Walkway. Dark: Wooof, Pote Snitkin and Ephant Mon at Tatooine: Marketplace.
 * Near miss: Light has 3 smugglers on table, but the third goes to Cloud City: Upper Plaza Corridor, so no site has 3.
 */
public class Achievement_scoundrels_Tests {
    private static final String ID = "scoundrels";

    private static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>() {{
                    put("han", "1_11");     // Han Solo
                    put("chewie", "2_3");     // Chewbacca
                    put("corellian", "2_6");     // Corellian
                    put("plaza", "5_84");     // Cloud City: Upper Plaza Corridor
                }},
                new HashMap<>() {{
                    put("wooof", "6_136");     // Wooof
                    put("pote", "6_119");     // Pote Snitkin
                    put("ephant", "6_101");     // Ephant Mon
                }});
    }

    @Test
    public void ScoundrelsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Scoundrels", row.name());
        assertEquals("You have 3 or more smugglers at the same site.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThirdSmugglerAtTheSiteEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetLSCard("chewie"));

        B07Table.lightDeploys(scn, scn.GetLSCard("corellian"), site, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThirdDarkSmugglerAtTheSiteEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("wooof"), scn.GetDSCard("pote"));

        B07Table.darkDeploys(scn, scn.GetDSCard("ephant"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeSmugglersAtTwoSitesDoNotEarnIt() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        var plaza = scn.GetLSCard("plaza");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("han"));
        scn.MoveCardsToLocation(plaza, scn.GetLSCard("chewie"));

        // Han at the Chasm Walkway; Chewbacca and the Corellian at the Upper Plaza Corridor: 1 and 2.
        B07Table.lightDeploys(scn, scn.GetLSCard("corellian"), plaza, 6);

        awards.AssertNobodyEarned(ID);
    }
}
