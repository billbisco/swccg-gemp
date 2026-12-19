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
 * Into The Asteroid Field (into-the-asteroid-field), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your Asteroid Sanctuary makes an opponent lose 2 or more Force at once."
 * Hoth (3_55) has two Asteroid Field sectors (4_81). Light's Corellian Corvette (1_140) controls the first, which carries
 * Light's Asteroid Sanctuary (4_17): "During each of your control phases, opponent loses X Force, where X = total number of
 * asteroid sectors at same system that are not occupied by opponent."
 * Near miss: Dark's TIE Fighter (1_304) occupies the second field, so X = 1.
 */
public class Achievement_into_the_asteroid_field_Tests {
    private static final String ID = "into-the-asteroid-field";

    @Test
    public void TheSanctuaryMakingDarkLoseTwoEarnsItForLightOnly() {
        var scn = B15Harness.asteroidSanctuary(false);
        var awards = AchievementRecorder.attach(scn);

        // Two asteroid sectors at Hoth, neither occupied by Dark: X = 2.
        assertEquals(2, B15Harness.sanctuaryDrains(scn, 2));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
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
    public void IntoTheAsteroidFieldCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Into The Asteroid Field", row.name());
        assertEquals("Your Asteroid Sanctuary makes an opponent lose 2 or more Force at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
