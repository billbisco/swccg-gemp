package com.gempukku.swccgo.achievements.b11;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Ground Assault (ground-assault), Ships and places, 1 points, Generic.
 * Catalog wording: "You have 3 or more combat vehicles on table at once."
 * <p>
 * Light deploys its 3th Snowspeeder (3_69) to Hoth: North Ridge (4th Marker) (3_62); Dark deploys its 3th Speeder
 * Bike (8_169) to Endor: Great Forest (8_165). Both are non-unique combat vehicles. See {@link CombatVehicles}.
 */
public class Achievement_ground_assault_Tests {
    private static final String ID = "ground-assault";

    @Test
    public void GroundAssaultCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Ground Assault", row.name());
        assertEquals("You have 3 or more combat vehicles on table at once.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightThirdCombatVehicleEarnsItForLightOnly() {
        var scn = CombatVehicles.scenario();
        scn.StartGame();

        // 2 Snowspeeders on the table + 1 deployed = 3.
        CombatVehicles.lightHasSnowspeeders(scn, 2);
        var awards = AchievementRecorder.attach(scn);
        CombatVehicles.lightDeploysAnotherSnowspeeder(scn, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkThirdCombatVehicleEarnsItForDarkOnly() {
        var scn = CombatVehicles.scenario();
        scn.StartGame();

        // 2 Speeder Bikes on the table + 1 deployed = 3.
        CombatVehicles.darkHasSpeederBikes(scn, 2);
        var awards = AchievementRecorder.attach(scn);
        CombatVehicles.darkDeploysAnotherSpeederBike(scn, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoCombatVehiclesEarnNothing() {
        var scn = CombatVehicles.scenario();
        scn.StartGame();

        // 1 Snowspeeders on the table + 1 deployed = 2: one short.
        CombatVehicles.lightHasSnowspeeders(scn, 1);
        var awards = AchievementRecorder.attach(scn);
        CombatVehicles.lightDeploysAnotherSnowspeeder(scn, 1);

        awards.AssertNobodyEarned(ID);
    }
}
