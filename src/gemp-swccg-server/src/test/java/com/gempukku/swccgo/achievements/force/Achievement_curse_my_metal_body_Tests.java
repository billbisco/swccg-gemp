package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Curse My Metal Body (curse-my-metal-body), Force group, 1 point.
 * Catalog wording: "An opponent completes a Force drain of 3 or more against you."
 */
public class Achievement_curse_my_metal_body_Tests {
    private static final String ID = "curse-my-metal-body";
    private static final String DRAINER = "your-powers-are-weak-old-man";

    @Test
    public void CurseMyMetalBodyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Curse My Metal Body", row.name());
        assertEquals("An opponent completes a Force drain of 3 or more against you.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void DarkDrainOfThreeEarnsItForLightSideOnly() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 1 + 2 Death Star sites = 3 against Light.
        ForceDrains.darkDrains(scn, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, DRAINER);
    }

    @Test
    public void LightDrainOfThreeEarnsItForDarkSideOnly() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ForceDrains.lightDrains(scn, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, DRAINER);
    }

    @Test
    public void DrainOfTwoEarnsNothing() {
        var scn = ForceDrains.open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 1 + 1 Death Star site = 2.
        ForceDrains.darkDrains(scn, 2);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(DRAINER);
    }
}
