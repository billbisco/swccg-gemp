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
 * That Blast Came From The Death Star! (that-blast-came-from-the-death-star), Ships and places, 1 points, Light Side.
 * Catalog wording: "Your capital starship is hit by an opponent's Superlaser Mark II."
 * The inverse of Fire At Will, Commander: Dark's Superlaser Mark II (9_182) hits Light's Mon Calamari Star Cruiser
 * (9_79, armor 5) at the Death Star II system, so Light earns it.
 * Near miss: Dark's Turbolaser Battery (1_323) on the Star Destroyer hits the same Star Cruiser; another weapon does not count.
 */
public class Achievement_that_blast_came_from_the_death_star_Tests {
    private static final String ID = "that-blast-came-from-the-death-star";

    @Test
    public void TheSuperlaserHittingYourStarCruiserEarnsItForLightOnly() {
        var scn = B15Harness.deathStarII();
        var awards = AchievementRecorder.attach(scn);

        // 2 + 2 + 2 = 6 > the Star Cruiser's armor 5: hit.
        B15Harness.darkFiresInBattle(scn, scn.GetDSCard("deathStarII"), scn.GetDSCard("superlaser"), scn.GetLSCard("cruiser"), 2, 2, 2);

        assertTrue(scn.GetLSCard("cruiser").isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ATurbolaserBatteryHitEarnsNothing() {
        var scn = B15Harness.deathStarII();
        var awards = AchievementRecorder.attach(scn);

        // Turbolaser Battery: 4 + 4 - 2 (capital target) = 6 > armor 5: hit, but not by the Superlaser.
        B15Harness.darkFiresInBattle(scn, scn.GetDSCard("deathStarII"), scn.GetDSCard("battery"), scn.GetLSCard("cruiser"), 4, 4);

        assertTrue(scn.GetLSCard("cruiser").isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThatBlastCameFromTheDeathStarCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("That Blast Came From The Death Star!", row.name());
        assertEquals("Your capital starship is hit by an opponent's Superlaser Mark II.", row.description());
        assertEquals(1, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
