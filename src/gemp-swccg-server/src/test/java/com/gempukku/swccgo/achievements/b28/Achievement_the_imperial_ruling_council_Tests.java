package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * The Imperial Ruling Council (the-imperial-ruling-council), People, 3 points, Dark Side.
 * Catalog wording: "You have the Emperor, Janus Greejatus and Sim Aloo at the same location."
 * <p>
 * Emperor (Reflections Gold) and Janus Greejatus (Death Star II) wait at Tatooine: Marketplace; Sim Aloo (Death Star II),
 * "Deploys -3 to Emperor's site", is deployed to them or elsewhere.
 */
public class Achievement_the_imperial_ruling_council_Tests {
    private static final String ID = "the-imperial-ruling-council";

    private static VirtualTableScenario table() {
        return B28Table.open(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("emperor", "15_160");   // Emperor (Reflections Gold)
                    put("janus", "9_110");      // Janus Greejatus
                    put("sim", "9_120");        // Sim Aloo
                    put("senate", "12_167");    // Coruscant: Galactic Senate (Dark)
                }});
    }

    @Test
    public void TheImperialRulingCouncilCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Imperial Ruling Council", row.name());
        assertEquals("You have the Emperor, Janus Greejatus and Sim Aloo at the same location.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SimAlooDeployedToTheEmperorAndJanusEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("emperor"), scn.GetDSCard("janus"));

        // Sim Aloo costs 6, 3 at the Emperor's site.
        B28Table.darkDeploys(scn, scn.GetDSCard("sim"), marketplace, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SimAlooAtAnotherLocationDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var senate = scn.GetDSCard("senate");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("emperor"), scn.GetDSCard("janus"));

        B28Table.darkDeploys(scn, scn.GetDSCard("sim"), senate, 7);

        awards.AssertNobodyEarned(ID);
    }
}
