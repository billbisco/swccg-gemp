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
 * Intruder (intruder), Ships and places, 3 points, Generic.
 * Catalog wording: "Your Intruder Missile hits a capital starship."
 * At Kashyyyk (2_64) Light's B-wing Attack Fighter (7_140, "Each of its destiny draws is +1") fires its Intruder Missile
 * (7_159) at Dark's Imperial-Class Star Destroyer (1_302, armor 6); Dark's TIE Bomber (4_173) fires its Intruder Missile
 * (7_322) at Light's Corellian Corvette (1_140, armor 4). "Draw destiny. Target hit if total destiny > defense value."
 * Near miss: the B-wing's missile draws 5 (+1 = 6) and misses the Star Destroyer.
 */
public class Achievement_intruder_Tests {
    private static final String ID = "intruder";

    /** Kashyyyk with Light's B-wing and Corvette and Dark's Star Destroyer and TIE Bomber, each fighter with its missile. */
    private static VirtualTableScenario ready() {
        var scn = B15Harness.scenario(
                Map.of("kashyyyk", "2_64", "bwing", "7_140", "missile", "7_159", "corvette", "1_140"),
                Map.of("destroyer", "1_302", "bomber", "4_173", "missile", "7_322"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("bwing"), scn.GetLSCard("corvette"), scn.GetDSCard("destroyer"), scn.GetDSCard("bomber"));
        scn.AttachCardsTo(scn.GetLSCard("bwing"), scn.GetLSCard("missile"));
        scn.AttachCardsTo(scn.GetDSCard("bomber"), scn.GetDSCard("missile"));
        return scn;
    }

    @Test
    public void TheBwingsMissileHittingTheStarDestroyerEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // 6 + 1 (B-wing) = 7 > the Star Destroyer's armor 6: hit.
        B15Harness.lightFiresInBattle(scn, scn.GetLSCard("kashyyyk"), scn.GetLSCard("missile"), scn.GetDSCard("destroyer"), 6);

        assertEquals(6, scn.GetDefense(scn.GetDSCard("destroyer")));
        assertTrue(scn.GetDSCard("destroyer").isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheTieBombersMissileHittingTheCorvetteEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // 5 > the Corvette's armor 4: hit.
        B15Harness.darkFiresInBattle(scn, scn.GetLSCard("kashyyyk"), scn.GetDSCard("missile"), scn.GetLSCard("corvette"), 5);

        assertEquals(4, scn.GetDefense(scn.GetLSCard("corvette")));
        assertTrue(scn.GetLSCard("corvette").isHit());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AMissEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // 5 + 1 (B-wing) = 6 is not more than armor 6: missed.
        B15Harness.lightFiresInBattle(scn, scn.GetLSCard("kashyyyk"), scn.GetLSCard("missile"), scn.GetDSCard("destroyer"), 5);

        assertFalse(scn.GetDSCard("destroyer").isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void IntruderCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Intruder", row.name());
        assertEquals("Your Intruder Missile hits a capital starship.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }
}
