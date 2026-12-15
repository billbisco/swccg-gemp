package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Don't Underestimate The Force (dont-underestimate-the-force), Force group, 3 points.
 * Catalog wording: "You complete a Force drain of 5 or more."
 */
public class Achievement_dont_underestimate_the_force_Tests {
    private static final String ID = "dont-underestimate-the-force";
    private static final String LOWER = "your-powers-are-weak-old-man";
    private static final String HIGHER = "the-power-of-the-force";

    @Test
    public void DontUnderestimateTheForceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Don't Underestimate The Force", row.name());
        assertEquals("You complete a Force drain of 5 or more.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void DrainOfFiveByDarkSideEarnsItAndNotTheSix() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Alderaan is 1, plus 4 Death Star sites Dark controls: the drain is 5.
        ForceDrains.darkDrains(scn, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        // Each Force paid is its own result, carrying the total so far, so the 3+ row is reported at 3, 4 and 5.
        assertEquals(3, awards.Count(scn.DS, LOWER));
        awards.AssertNobodyEarned(HIGHER);
    }

    @Test
    public void DrainOfFiveByLightSideEarnsItAndNotTheSix() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Tanus Spijek adds 1 at Alderaan for each of 5 Yavin 4 sites. Alderaan has no Dark Side icons.
        ForceDrains.lightDrains(scn, 5);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(3, awards.Count(scn.LS, LOWER));
        awards.AssertNobodyEarned(HIGHER);
    }

    @Test
    public void DrainOfFourEarnsNothing() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 1 + 3 Death Star sites = 4, one under the line.
        ForceDrains.darkDrains(scn, 4);

        awards.AssertNobodyEarned(ID);
        assertEquals(2, awards.Count(scn.DS, LOWER));
    }
}
