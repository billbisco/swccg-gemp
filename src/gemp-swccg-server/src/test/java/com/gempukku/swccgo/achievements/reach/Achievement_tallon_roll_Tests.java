package com.gempukku.swccgo.achievements.reach;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tallon Roll (tallon-roll), Reach group, 3 points.
 * Catalog wording: "Your Tallon Roll is successful."
 */
public class Achievement_tallon_roll_Tests {
    private static final String ID = "tallon-roll";
    private static final String MIRROR = "right-behind-you";

    @Test
    public void TallonRollCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Tallon Roll", row.name());
        assertEquals("Your Tallon Roll is successful.", row.description());
        assertEquals(3, row.points());
        assertEquals("Starfighters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ASuccessfulTallonRollEarnsItForDarkSideAndTheMirrorForLightSide() {
        VirtualTableScenario scn = TallonRollHarness.table();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        TallonRollHarness.playSuccess(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, MIRROR);
        awards.AssertNotEarned(scn.DS, MIRROR);
    }

    @Test
    public void AFailedTallonRollEarnsNothing() {
        VirtualTableScenario scn = TallonRollHarness.table();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        TallonRollHarness.playFailedDraw(scn);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
    }
}
