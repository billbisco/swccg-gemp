package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Intelligence Network (intelligence-network), People, 3 points, Generic.
 * Catalog wording: "You have 3 or more information brokers on table."
 * <p>
 * Two information brokers are on table; the third is deployed. Light: Talon Karrde, Mirax and Leebo (Reflections II)
 * at Cloud City: Chasm Walkway. Dark: Labria, Lathe and Murttoc Yine at Tatooine: Marketplace.
 * Near miss: Dark has Labria and Lathe and deploys Garindan (a spy, not an information broker).
 */
public class Achievement_intelligence_network_Tests {
    private static final String ID = "intelligence-network";

    private static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>() {{
                    put("talon", "10_24");     // Talon Karrde
                    put("mirax", "10_12");     // Mirax
                    put("leebo", "10_9");     // Leebo
                }},
                new HashMap<>() {{
                    put("labria", "1_184");     // Labria
                    put("lathe", "11_59");     // Lathe
                    put("murttoc", "6_114");     // Murttoc Yine
                    put("garindan", "1_177");     // Garindan: a spy
                }});
    }

    @Test
    public void IntelligenceNetworkCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Intelligence Network", row.name());
        assertEquals("You have 3 or more information brokers on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThirdLightBrokerDeployedEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("talon"), scn.GetLSCard("mirax"));

        B07Table.lightDeploys(scn, scn.GetLSCard("leebo"), site, 8);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThirdDarkBrokerDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("labria"), scn.GetDSCard("lathe"));

        B07Table.darkDeploys(scn, scn.GetDSCard("murttoc"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoBrokersAndASpyDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("labria"), scn.GetDSCard("lathe"));

        B07Table.darkDeploys(scn, scn.GetDSCard("garindan"), site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
