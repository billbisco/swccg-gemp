package com.gempukku.swccgo.achievements.b11;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Mechanized Division (mechanized-division), Ships and places, 5 points, Generic.
 * Catalog wording: "You have 7 or more combat vehicles on table at once."
 * <p>
 * Light deploys its 7th Snowspeeder (3_69) to Hoth: North Ridge (4th Marker) (3_62); Dark deploys its 7th Speeder
 * Bike (8_169) to Endor: Great Forest (8_165). Both are non-unique combat vehicles. See {@link CombatVehicles}.
 */
public class Achievement_mechanized_division_Tests {
    private static final String ID = "mechanized-division";

    @Test
    public void MechanizedDivisionCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Mechanized Division", row.name());
        assertEquals("You have 7 or more combat vehicles on table at once.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightSeventhCombatVehicleEarnsItForLightOnly() {
        var scn = CombatVehicles.scenario();
        scn.StartGame();

        // 6 Snowspeeders on the table + 1 deployed = 7.
        CombatVehicles.lightHasSnowspeeders(scn, 6);
        var awards = AchievementRecorder.attach(scn);
        CombatVehicles.lightDeploysAnotherSnowspeeder(scn, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkSeventhCombatVehicleEarnsItForDarkOnly() {
        var scn = CombatVehicles.scenario();
        scn.StartGame();

        // 6 Speeder Bikes on the table + 1 deployed = 7.
        CombatVehicles.darkHasSpeederBikes(scn, 6);
        var awards = AchievementRecorder.attach(scn);
        CombatVehicles.darkDeploysAnotherSpeederBike(scn, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SixCombatVehiclesEarnNothing() {
        var scn = CombatVehicles.scenario();
        scn.StartGame();

        // 5 Snowspeeders on the table + 1 deployed = 6: one short.
        CombatVehicles.lightHasSnowspeeders(scn, 5);
        var awards = AchievementRecorder.attach(scn);
        CombatVehicles.lightDeploysAnotherSnowspeeder(scn, 5);

        awards.AssertNobodyEarned(ID);
    }
}
