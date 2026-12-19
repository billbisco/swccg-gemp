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
 * Direct Hit (direct-hit), Ships and places, 1 points, Generic.
 * Catalog wording: "Your starship is hit by an opponent's weapon."
 * At Kashyyyk (2_64) Dark's Turbolaser Battery (1_323, on an Imperial-Class Star Destroyer 1_302) fires at Light's
 * Corellian Corvette (1_140, armor 4): "Draw two destiny. Subtract 2 if targeting a capital starship." Light's Heavy
 * Turbolaser Battery (9_89, on a Mon Calamari Star Cruiser 9_79) fires at the Star Destroyer (armor 6): "Subtract 1
 * when targeting a capital starship." The player whose starship is hit earns it.
 * Near miss: the Turbolaser Battery misses the Corvette.
 */
public class Achievement_direct_hit_Tests {
    private static final String ID = "direct-hit";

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
    public void YourCorvetteHitByTheTurbolaserBatteryEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // 4 + 3 - 2 = 5 > the Corvette's armor 4: hit.
        B15Harness.darkFiresInBattle(scn, scn.GetLSCard("kashyyyk"), scn.GetDSCard("battery"), scn.GetLSCard("corvette"), 4, 3);

        assertEquals(4, scn.GetDefense(scn.GetLSCard("corvette")));
        assertTrue(scn.GetLSCard("corvette").isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void YourStarDestroyerHitByTheHeavyTurbolaserBatteryEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // 4 + 4 - 1 = 7 > the Star Destroyer's armor 6: hit.
        B15Harness.lightFiresInBattle(scn, scn.GetLSCard("kashyyyk"), scn.GetLSCard("heavy"), scn.GetDSCard("destroyer"), 4, 4);

        assertEquals(6, scn.GetDefense(scn.GetDSCard("destroyer")));
        assertTrue(scn.GetDSCard("destroyer").isHit());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AMissEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // 1 + 1 - 2 = 0 is not more than armor 4: missed.
        B15Harness.darkFiresInBattle(scn, scn.GetLSCard("kashyyyk"), scn.GetDSCard("battery"), scn.GetLSCard("corvette"), 1, 1);

        assertFalse(scn.GetLSCard("corvette").isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DirectHitCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Direct Hit", row.name());
        assertEquals("Your starship is hit by an opponent's weapon.", row.description());
        assertEquals(1, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }
}
