package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Tibanna Gas (tibanna-gas), People, 3 points, Generic.
 * Catalog wording: "You have 3 or more gas miners on Cloud City."
 * <p>
 * Two Tibanna Gas Miners wait at a Cloud City site; the third is deployed there. Light: Cloud City: Chasm Walkway.
 * Dark: Cloud City: Upper Walkway (7_273).
 * Near miss: Light's third miner is deployed to Tatooine: Cantina, so only 2 are on Cloud City.
 */
public class Achievement_tibanna_gas_Tests {
    private static final String ID = "tibanna-gas";

    private static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>() {{
                    put("miner1", "5_8");     // Tibanna Gas Miner
                    put("miner2", "5_8");
                    put("miner3", "5_8");
                    put("cantina", "1_128");     // Tatooine: Cantina
                }},
                new HashMap<>() {{
                    put("miner1", "5_102");     // Tibanna Gas Miner
                    put("miner2", "5_102");
                    put("miner3", "5_102");
                    put("walkway", "7_273");     // Cloud City: Upper Walkway
                }});
    }

    @Test
    public void TibannaGasCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Tibanna Gas", row.name());
        assertEquals("You have 3 or more gas miners on Cloud City.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThirdMinerOnCloudCityEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("miner1"), scn.GetLSCard("miner2"));

        B07Table.lightDeploys(scn, scn.GetLSCard("miner3"), site, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThirdDarkMinerOnCloudCityEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSCard("walkway");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetDSCard("miner1"), scn.GetDSCard("miner2"));

        B07Table.darkDeploys(scn, scn.GetDSCard("miner3"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThirdMinerOnTatooineDoesNotEarnIt() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("miner1"), scn.GetLSCard("miner2"));

        // 3 gas miners on table, 2 of them on Cloud City.
        B07Table.lightDeploys(scn, scn.GetLSCard("miner3"), cantina, 6);

        awards.AssertNobodyEarned(ID);
    }
}
