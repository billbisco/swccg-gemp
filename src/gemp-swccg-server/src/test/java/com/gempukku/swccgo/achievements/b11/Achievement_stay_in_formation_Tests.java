package com.gempukku.swccgo.achievements.b11;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Stay In Formation (stay-in-formation), Ships and places, 3 points, Generic.
 * Catalog wording: "You have 4 or more copies of the same non-unique vehicle on table at once."
 * <p>
 * Light: Snowspeeder (3_69, non-unique) at Hoth: North Ridge (4th Marker) (3_62); the near miss mixes in a
 * Sandspeeder (7_156, another non-unique T-47 with a different title). Dark: Speeder Bike (8_169, non-unique) at
 * Endor: Great Forest (8_165).
 */
public class Achievement_stay_in_formation_Tests {
    private static final String ID = "stay-in-formation";

    @Test
    public void StayInFormationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Stay In Formation", row.name());
        assertEquals("You have 4 or more copies of the same non-unique vehicle on table at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightFourthSnowspeederEarnsItForLightOnly() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, scn.GetLSCard("snowspeeder1"), scn.GetLSCard("snowspeeder2"), scn.GetLSCard("snowspeeder3"));
        var awards = AchievementRecorder.attach(scn);

        B11Table.lightDeploys(scn, scn.GetLSCard("snowspeeder4"), ridge, 3);

        // 3 on the table + 1 deployed = 4 Snowspeeders.
        assertEquals(4, copies(scn, scn.LS, "Snowspeeder"));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkFourthSpeederBikeEarnsItForDarkOnly() {
        var scn = scenario();
        scn.StartGame();
        var forest = scn.GetDSCard("forest");
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetDSCard("bike1"), scn.GetDSCard("bike2"), scn.GetDSCard("bike3"));
        var awards = AchievementRecorder.attach(scn);

        B11Table.darkDeploys(scn, scn.GetDSCard("bike4"), forest, 3);

        // 3 on the table + 1 deployed = 4 Speeder Bikes.
        assertEquals(4, copies(scn, scn.DS, "Speeder Bike"));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeSnowspeedersAndASandspeederEarnNothing() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, scn.GetLSCard("snowspeeder1"), scn.GetLSCard("snowspeeder2"), scn.GetLSCard("sandspeeder"));
        var awards = AchievementRecorder.attach(scn);

        B11Table.lightDeploys(scn, scn.GetLSCard("snowspeeder3"), ridge, 3);

        // 4 non-unique vehicles, but only 3 of them share a title.
        assertEquals(3, copies(scn, scn.LS, "Snowspeeder"));
        assertEquals(1, copies(scn, scn.LS, "Sandspeeder"));
        awards.AssertNobodyEarned(ID);
    }

    private static int copies(VirtualTableScenario scn, String player, String title) {
        return Filters.filterActive(scn.game(), null, Filters.and(Filters.owner(player), Filters.vehicle, Filters.title(title))).size();
    }

    private static VirtualTableScenario scenario() {
        return B11Table.open(
                new HashMap<>() {{
                    put("ridge", "3_62");
                    put("snowspeeder1", "3_69");
                    put("snowspeeder2", "3_69");
                    put("snowspeeder3", "3_69");
                    put("snowspeeder4", "3_69");
                    put("sandspeeder", "7_156");
                }},
                new HashMap<>() {{
                    put("forest", "8_165");
                    put("bike1", "8_169");
                    put("bike2", "8_169");
                    put("bike3", "8_169");
                    put("bike4", "8_169");
                }});
    }
}
