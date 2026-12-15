package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Suddenly Silenced (suddenly-silenced), Force group, 1 point.
 * Catalog wording: "An opponent completes a Force drain of 6 or more against you."
 */
public class Achievement_suddenly_silenced_Tests {
    private static final String ID = "suddenly-silenced";
    private static final String FIVE = "i-felt-a-great-disturbance";

    @Test
    public void SuddenlySilencedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Suddenly Silenced", row.name());
        assertEquals("An opponent completes a Force drain of 6 or more against you.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void DarkDrainOfSixEarnsItForLightSideOnly() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrains(scn, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(2, awards.Count(scn.LS, FIVE));
    }

    @Test
    public void LightDrainOfSixEarnsItForDarkSideOnly() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.lightDrains(scn, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(2, awards.Count(scn.DS, FIVE));
    }

    @Test
    public void DrainOfFiveDoesNotEarnIt() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.darkDrains(scn, 5);

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, FIVE);
    }
}
