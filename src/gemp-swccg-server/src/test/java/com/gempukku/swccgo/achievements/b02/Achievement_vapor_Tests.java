package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Vapor (vapor), People, 3 points, Light Side.
 * Catalog wording: "You have Ardon \"Vapor\" Crell at the Audience Chamber and 2 or more Moisture Farmers on table."
 * <p>
 * Moisture Farmer: "Power and forfeit +1 when Ardon Crell at Audience Chamber." 2 Moisture Farmers wait at Tatooine:
 * Marketplace; Light deploys Ardon "Vapor" Crell ("Deploys free on Tatooine") to Jabba's Palace: Audience Chamber.
 */
public class Achievement_vapor_Tests {
    private static final String ID = "vapor";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("chamber", "6_081");    // Jabba's Palace: Audience Chamber (Light)
                    put("farmer1", "7_033");    // Moisture Farmer
                    put("farmer2", "7_033");
                    put("ardon", "6_002");      // Ardon "Vapor" Crell
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void VaporCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Vapor", row.name());
        assertEquals("You have Ardon \"Vapor\" Crell at the Audience Chamber and 2 or more Moisture Farmers on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ArdonAtTheAudienceChamberWithTwoFarmersEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var chamber = scn.GetLSCard("chamber");
        var farmer1 = scn.GetLSCard("farmer1");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(marketplace, farmer1, scn.GetLSCard("farmer2"));
        assertEquals(1, scn.GetPower(farmer1), 0.001);

        B02Table.lightDeploys(scn, scn.GetLSCard("ardon"), chamber, 2);
        // Moisture Farmer: power 1, +1 now that Ardon Crell is at the Audience Chamber.
        assertEquals(2, scn.GetPower(farmer1), 0.001);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ArdonAtTheMarketplaceDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var chamber = scn.GetLSCard("chamber");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("farmer1"), scn.GetLSCard("farmer2"));

        // 2 Moisture Farmers on table, but Ardon joins them at the Marketplace, not the Audience Chamber.
        B02Table.lightDeploys(scn, scn.GetLSCard("ardon"), marketplace, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ArdonAtTheAudienceChamberWithOneFarmerDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var chamber = scn.GetLSCard("chamber");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("farmer1"));

        // Only 1 Moisture Farmer on table.
        B02Table.lightDeploys(scn, scn.GetLSCard("ardon"), chamber, 2);

        awards.AssertNobodyEarned(ID);
    }
}
