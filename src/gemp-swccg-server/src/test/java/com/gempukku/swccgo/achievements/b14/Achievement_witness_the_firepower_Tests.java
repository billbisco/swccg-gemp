package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Witness The Firepower (witness-the-firepower), Ships and places, 3 points, Generic.
 * Catalog wording: "Your total power in a battle at a system or sector is 30 or more."
 * Dark: the Executor (4_167) and three Imperial-Class Star Destroyers (1_302) battle with 36 power at Kashyyyk (2_64).
 * Light: Home One (9_74) and three Mon Calamari Star Cruisers (9_79) battle with 30 power.
 * Near miss: Home One, two Star Cruisers and a Corellian Corvette (1_140): 28 power.
 * The total is read when the battle's result is determined (no battle destiny is drawn here).
 */
public class Achievement_witness_the_firepower_Tests {
    private static final String ID = "witness-the-firepower";

    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64", "homeOne", "9_74", "cruiser1", "9_79", "cruiser2", "9_79", "cruiser3", "9_79", "corvette", "1_140"),
                Map.of("executor", "4_167", "isd1", "1_302", "isd2", "1_302", "isd3", "1_302"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        return scn;
    }

    @Test
    public void ThirtySixPowerForDarkEarnsItForDarkOnly() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("executor"), scn.GetDSCard("isd1"), scn.GetDSCard("isd2"), scn.GetDSCard("isd3"),
                scn.GetLSCard("homeOne"), scn.GetLSCard("cruiser1"));
        var awards = AchievementRecorder.attach(scn);

        // Executor 12 + 8 + 8 + 8 = 36 against Home One 9 + 7 = 16: Light owes 20.
        FleetHarness.darkWinsBattle(scn, kashyyyk, 20);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThirtyPowerForLightEarnsItForLightOnly() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("homeOne"), scn.GetLSCard("cruiser1"), scn.GetLSCard("cruiser2"), scn.GetLSCard("cruiser3"),
                scn.GetDSCard("isd1"), scn.GetDSCard("isd2"));
        var awards = AchievementRecorder.attach(scn);

        // Home One 9 + 7 + 7 + 7 = 30 against 8 + 8 = 16: Dark owes 14.
        FleetHarness.lightWinsBattle(scn, kashyyyk, 14);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwentyEightPowerEarnsNothing() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("homeOne"), scn.GetLSCard("cruiser1"), scn.GetLSCard("cruiser2"), scn.GetLSCard("corvette"),
                scn.GetDSCard("isd1"), scn.GetDSCard("isd2"));
        var awards = AchievementRecorder.attach(scn);

        // Home One 9 + 7 + 7 + Corellian Corvette 5 = 28 against 8 + 8 = 16: Dark owes 12.
        FleetHarness.lightWinsBattle(scn, kashyyyk, 12);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void WitnessTheFirepowerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Witness The Firepower", row.name());
        assertEquals("Your total power in a battle at a system or sector is 30 or more.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }
}
