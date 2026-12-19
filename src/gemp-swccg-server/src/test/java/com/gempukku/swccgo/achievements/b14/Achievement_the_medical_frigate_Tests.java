package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * The Medical Frigate (the-medical-frigate), Ships and places, 3 points, Light Side.
 * Catalog wording: "You win a battle at a system in which your Nebulon-B Frigate or Redemption participates."
 * Light's Nebulon-B Frigate (9_80) beats a TIE Fighter (1_304) at Kashyyyk (2_64).
 * Near miss: a Corellian Corvette (1_140) wins instead.
 */
public class Achievement_the_medical_frigate_Tests {
    private static final String ID = "the-medical-frigate";

    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64", "frigate", "9_80", "corvette", "1_140"),
                Map.of("tie", "1_304"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        return scn;
    }

    @Test
    public void TheFrigateWinningAtKashyyykEarnsItForLightOnly() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("frigate"), scn.GetDSCard("tie"));
        var awards = AchievementRecorder.attach(scn);

        // Nebulon-B Frigate 4 against the TIE Fighter's 1: Dark owes 3.
        FleetHarness.lightWinsBattle(scn, kashyyyk, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ACorvetteWinningEarnsNothing() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("corvette"), scn.GetDSCard("tie"));
        var awards = AchievementRecorder.attach(scn);

        // Corellian Corvette 5 against the TIE Fighter's 1: Dark owes 4.
        FleetHarness.lightWinsBattle(scn, kashyyyk, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TheMedicalFrigateCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Medical Frigate", row.name());
        assertEquals("You win a battle at a system in which your Nebulon-B Frigate or Redemption participates.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
