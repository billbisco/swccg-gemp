package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Power Of The Force (the-power-of-the-force), Force group, 5 points.
 * Catalog wording: "You complete a Force drain of 6 or more."
 */
public class Achievement_the_power_of_the_force_Tests {
    private static final String ID = "the-power-of-the-force";
    private static final String FIVE = "dont-underestimate-the-force";
    private static final String THREE = "your-powers-are-weak-old-man";

    @Test
    public void ThePowerOfTheForceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Power Of The Force", row.name());
        assertEquals("You complete a Force drain of 6 or more.", row.description());
        assertEquals(5, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void DrainOfSixByDarkSideEarnsItAndTheLowerRows() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Alderaan is 1, plus 5 Death Star sites Dark controls: the drain is 6.
        ForceDrains.darkDrains(scn, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        // Totals so far are reported as each Force is paid: 5+ at 5 and 6, 3+ at 3, 4, 5 and 6.
        assertEquals(2, awards.Count(scn.DS, FIVE));
        assertEquals(4, awards.Count(scn.DS, THREE));
    }

    @Test
    public void DrainOfSixByLightSideEarnsItAndTheLowerRows() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Tanus Spijek adds 1 at Alderaan for each of 6 Yavin 4 sites.
        ForceDrains.lightDrains(scn, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(2, awards.Count(scn.LS, FIVE));
        assertEquals(4, awards.Count(scn.LS, THREE));
    }

    @Test
    public void DrainOfFiveDoesNotEarnIt() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrains(scn, 5);

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.DS, FIVE);
    }
}
