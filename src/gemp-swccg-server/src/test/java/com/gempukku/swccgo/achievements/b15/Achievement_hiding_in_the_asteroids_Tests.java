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
 * Hiding In The Asteroids (hiding-in-the-asteroids), Ships and places, 1 points, Dark Side.
 * Catalog wording: "You lose 2 or more Force at once to an opponent's Asteroid Sanctuary."
 * The inverse of Into The Asteroid Field: Light's Asteroid Sanctuary (4_17) on one of two Asteroid Field sectors (4_81) at
 * Hoth (3_55) makes Dark lose 2 Force, so Dark earns it.
 * Near miss: Dark's TIE Fighter (1_304) occupies the second field, so Dark loses only 1.
 */
public class Achievement_hiding_in_the_asteroids_Tests {
    private static final String ID = "hiding-in-the-asteroids";

    @Test
    public void LosingTwoToTheSanctuaryEarnsItForDarkOnly() {
        var scn = B15Harness.asteroidSanctuary(false);
        var awards = AchievementRecorder.attach(scn);

        // Two asteroid sectors at Hoth, neither occupied by Dark: X = 2.
        assertEquals(2, B15Harness.sanctuaryDrains(scn, 2));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LosingOneEarnsNothing() {
        var scn = B15Harness.asteroidSanctuary(true);
        var awards = AchievementRecorder.attach(scn);

        // Dark occupies the second field: X = 1.
        assertEquals(1, B15Harness.sanctuaryDrains(scn, 1));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void HidingInTheAsteroidsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hiding In The Asteroids", row.name());
        assertEquals("You lose 2 or more Force at once to an opponent's Asteroid Sanctuary.", row.description());
        assertEquals(1, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
