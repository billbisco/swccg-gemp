package com.gempukku.swccgo.achievements.b15;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Turbolaser Batteries (turbolaser-batteries), Ships and places, 3 points, Generic.
 * Catalog wording: "Your Turbolaser Battery or Heavy Turbolaser Battery hits a capital starship."
 * At Kashyyyk (2_64) Dark's Turbolaser Battery (1_323, on an Imperial-Class Star Destroyer 1_302) hits Light's
 * Corellian Corvette (1_140, armor 4); Light's Heavy Turbolaser Battery (9_89, on a Mon Calamari Star Cruiser 9_79) hits
 * the Star Destroyer (armor 6).
 * Near miss: the Turbolaser Battery hits Light's X-wing (1_146), a starfighter, not a capital starship.
 */
public class Achievement_turbolaser_batteries_Tests {
    private static final String ID = "turbolaser-batteries";

    private static final Map<String, String> LIGHT = Map.of("kashyyyk", "2_64", "corvette", "1_140", "cruiser", "9_79", "heavy", "9_89", "xwing", "1_146");
    private static final Map<String, String> DARK = Map.of("destroyer", "1_302", "battery", "1_323");

    /**
     * Kashyyyk with Light's Corellian Corvette (armor 4), Mon Calamari Star Cruiser carrying a Heavy Turbolaser Battery
     * and X-wing (maneuver 4), and Dark's Imperial-Class Star Destroyer (armor 6) carrying a Turbolaser Battery.
     */
    private static VirtualTableScenario ready() {
        var scn = B15Harness.scenario(LIGHT, DARK);
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("corvette"), scn.GetLSCard("cruiser"), scn.GetLSCard("xwing"), scn.GetDSCard("destroyer"));
        scn.AttachCardsTo(scn.GetLSCard("cruiser"), scn.GetLSCard("heavy"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("battery"));
        return scn;
    }

    @Test
    public void TheTurbolaserBatteryHittingTheCorvetteEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // 4 + 3 - 2 = 5 > the Corvette's armor 4: hit.
        B15Harness.darkFiresInBattle(scn, scn.GetLSCard("kashyyyk"), scn.GetDSCard("battery"), scn.GetLSCard("corvette"), 4, 3);

        assertTrue(scn.GetLSCard("corvette").isHit());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheHeavyTurbolaserBatteryHittingTheStarDestroyerEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // 4 + 4 - 1 = 7 > the Star Destroyer's armor 6: hit.
        B15Harness.lightFiresInBattle(scn, scn.GetLSCard("kashyyyk"), scn.GetLSCard("heavy"), scn.GetDSCard("destroyer"), 4, 4);

        assertTrue(scn.GetDSCard("destroyer").isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void HittingAStarfighterEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Starfighter target: 6 + 6 - 5 = 7 > the X-wing's maneuver 4: hit, but not a capital starship.
        B15Harness.darkFiresInBattle(scn, scn.GetLSCard("kashyyyk"), scn.GetDSCard("battery"), scn.GetLSCard("xwing"), 6, 6);

        assertEquals(4, scn.GetDefense(scn.GetLSCard("xwing")));
        assertTrue(scn.GetLSCard("xwing").isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TurbolaserBatteriesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Turbolaser Batteries", row.name());
        assertEquals("Your Turbolaser Battery or Heavy Turbolaser Battery hits a capital starship.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }
}
