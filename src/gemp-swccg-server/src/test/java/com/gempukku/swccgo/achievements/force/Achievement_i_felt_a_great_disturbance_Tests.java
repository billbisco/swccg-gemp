package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I Felt A Great Disturbance (i-felt-a-great-disturbance), Force group, 1 point.
 * Catalog wording: "An opponent completes a Force drain of 5 or more against you."
 */
public class Achievement_i_felt_a_great_disturbance_Tests {
    private static final String ID = "i-felt-a-great-disturbance";
    private static final String LOWER = "curse-my-metal-body";

    @Test
    public void IFeltAGreatDisturbanceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Felt A Great Disturbance", row.name());
        assertEquals("An opponent completes a Force drain of 5 or more against you.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void DarkDrainOfFiveEarnsItForLightSideOnly() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrains(scn, 5);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(3, awards.Count(scn.LS, LOWER));
    }

    @Test
    public void LightDrainOfFiveEarnsItForDarkSideOnly() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.lightDrains(scn, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(3, awards.Count(scn.DS, LOWER));
    }

    @Test
    public void DrainOfFourDoesNotEarnIt() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrains(scn, 4);

        awards.AssertNobodyEarned(ID);
        assertEquals(2, awards.Count(scn.LS, LOWER));
    }
}
