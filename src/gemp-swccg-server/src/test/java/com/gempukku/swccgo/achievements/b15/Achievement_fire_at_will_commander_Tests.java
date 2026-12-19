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
 * Fire At Will, Commander (fire-at-will-commander), Ships and places, 5 points, Dark Side.
 * Catalog wording: "Your Superlaser Mark II hits a capital starship."
 * At the Death Star II system (orbiting Endor, That Thing's Operational on its Reactor Core) Dark's Imperial-Class Star
 * Destroyer (1_302) battles Light's Mon Calamari Star Cruiser (9_79, armor 5). In the weapons segment Dark fires the
 * Superlaser Mark II (9_182, "Draw three destiny. Target hit if total destiny > defense value") at the Star Cruiser.
 * Near miss: the same shot with three destinies of 1 misses.
 */
public class Achievement_fire_at_will_commander_Tests {
    private static final String ID = "fire-at-will-commander";

    @Test
    public void TheSuperlaserHittingTheStarCruiserEarnsItForDarkOnly() {
        var scn = B15Harness.deathStarII();
        var awards = AchievementRecorder.attach(scn);

        // 2 + 2 + 2 = 6 > the Star Cruiser's armor 5: hit.
        B15Harness.darkFiresInBattle(scn, scn.GetDSCard("deathStarII"), scn.GetDSCard("superlaser"), scn.GetLSCard("cruiser"), 2, 2, 2);

        assertEquals(5, scn.GetDefense(scn.GetLSCard("cruiser")));
        assertTrue(scn.GetLSCard("cruiser").isHit());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheSuperlaserMissingEarnsNothing() {
        var scn = B15Harness.deathStarII();
        var awards = AchievementRecorder.attach(scn);

        // 1 + 1 + 1 = 3 is not more than armor 5: missed.
        B15Harness.darkFiresInBattle(scn, scn.GetDSCard("deathStarII"), scn.GetDSCard("superlaser"), scn.GetLSCard("cruiser"), 1, 1, 1);

        assertFalse(scn.GetLSCard("cruiser").isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FireAtWillCommanderCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fire At Will, Commander", row.name());
        assertEquals("Your Superlaser Mark II hits a capital starship.", row.description());
        assertEquals(5, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
