package com.gempukku.swccgo.achievements.b11;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Armored Column (armored-column), Ships and places, 3 points, Generic.
 * Catalog wording: "You have 5 or more combat vehicles on table at once."
 * <p>
 * Light deploys its 5th Snowspeeder (3_69) to Hoth: North Ridge (4th Marker) (3_62); Dark deploys its 5th Speeder
 * Bike (8_169) to Endor: Great Forest (8_165). Both are non-unique combat vehicles. See {@link CombatVehicles}.
 */
public class Achievement_armored_column_Tests {
    private static final String ID = "armored-column";

    @Test
    public void ArmoredColumnCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Armored Column", row.name());
        assertEquals("You have 5 or more combat vehicles on table at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightFifthCombatVehicleEarnsItForLightOnly() {
        var scn = CombatVehicles.scenario();
        scn.StartGame();

        // 4 Snowspeeders on the table + 1 deployed = 5.
        CombatVehicles.lightHasSnowspeeders(scn, 4);
        var awards = AchievementRecorder.attach(scn);
        CombatVehicles.lightDeploysAnotherSnowspeeder(scn, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkFifthCombatVehicleEarnsItForDarkOnly() {
        var scn = CombatVehicles.scenario();
        scn.StartGame();

        // 4 Speeder Bikes on the table + 1 deployed = 5.
        CombatVehicles.darkHasSpeederBikes(scn, 4);
        var awards = AchievementRecorder.attach(scn);
        CombatVehicles.darkDeploysAnotherSpeederBike(scn, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FourCombatVehiclesEarnNothing() {
        var scn = CombatVehicles.scenario();
        scn.StartGame();

        // 3 Snowspeeders on the table + 1 deployed = 4: one short.
        CombatVehicles.lightHasSnowspeeders(scn, 3);
        var awards = AchievementRecorder.attach(scn);
        CombatVehicles.lightDeploysAnotherSnowspeeder(scn, 3);

        awards.AssertNobodyEarned(ID);
    }
}
