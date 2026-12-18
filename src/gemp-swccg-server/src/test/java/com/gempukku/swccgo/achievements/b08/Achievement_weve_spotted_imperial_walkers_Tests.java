package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * We've Spotted Imperial Walkers (weve-spotted-imperial-walkers), Force, 1 point, Light Side. The inverse row of
 * You May Start Your Landing.
 * Catalog wording: "You lose 3 or more Force to an opponent's You May Start Your Landing in one turn."
 * <p>
 * Setup and steps: {@link LandingHarness}.
 */
public class Achievement_weve_spotted_imperial_walkers_Tests {
    private static final String ID = "weve-spotted-imperial-walkers";

    @Test
    public void WeveSpottedImperialWalkersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("We've Spotted Imperial Walkers", row.name());
        assertEquals("You lose 3 or more Force to an opponent's You May Start Your Landing in one turn.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void LosingThreeToTheEffectEarnsItForLightOnly() {
        var scn = LandingHarness.scenario();
        LandingHarness.setUp(scn, 3);
        var awards = AchievementRecorder.attach(scn);

        LandingHarness.darkUsesTheEffect(scn, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LosingTwoToTheEffectEarnsNothing() {
        var scn = LandingHarness.scenario();
        LandingHarness.setUp(scn, 2);
        var awards = AchievementRecorder.attach(scn);

        LandingHarness.darkUsesTheEffect(scn, 2);

        awards.AssertNobodyEarned(ID);
    }
}
