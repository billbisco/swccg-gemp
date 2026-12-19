package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Power Converters (power-converters), People, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Moisture Farmers on table."
 * <p>
 * 2 Moisture Farmers wait at Tatooine: Marketplace (exterior Tatooine site); Light deploys a 3rd there.
 */
public class Achievement_power_converters_Tests {
    private static final String ID = "power-converters";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("farmer1", "7_033");    // Moisture Farmer
                    put("farmer2", "7_033");
                    put("farmer3", "7_033");
                    put("ardon", "6_002");      // Ardon "Vapor" Crell
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void PowerConvertersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Power Converters", row.name());
        assertEquals("You have 3 or more Moisture Farmers on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void AThirdMoistureFarmerEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("farmer1"), scn.GetLSCard("farmer2"));
        awards.AssertNobodyEarned(ID);

        B02Table.lightDeploys(scn, scn.GetLSCard("farmer3"), marketplace, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void ArdonCrellAsTheThirdFarmerDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("farmer1"), scn.GetLSCard("farmer2"));

        // Ardon "Vapor" Crell speaks for the farmers but is not titled Moisture Farmer.
        B02Table.lightDeploys(scn, scn.GetLSCard("ardon"), marketplace, 4);

        awards.AssertNobodyEarned(ID);
    }
}
