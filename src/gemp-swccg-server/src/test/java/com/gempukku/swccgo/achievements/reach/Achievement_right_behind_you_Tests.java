package com.gempukku.swccgo.achievements.reach;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Right Behind You (right-behind-you), Reach group, 1 point.
 * Catalog wording: "An opponent's Tallon Roll is successful against you."
 */
public class Achievement_right_behind_you_Tests {
    private static final String ID = "right-behind-you";
    private static final String MIRROR = "tallon-roll";

    @Test
    public void RightBehindYouCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Right Behind You", row.name());
        assertEquals("An opponent's Tallon Roll is successful against you.", row.description());
        assertEquals(1, row.points());
        assertEquals("Starfighters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ASuccessfulTallonRollEarnsTheMirrorForThePlayerWhoLostTheStarfighter() {
        VirtualTableScenario scn = TallonRollHarness.table();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        TallonRollHarness.playSuccess(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, MIRROR);
    }

    @Test
    public void AFailedTallonRollDoesNotEarnTheMirror() {
        VirtualTableScenario scn = TallonRollHarness.table();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        TallonRollHarness.playFailedDraw(scn);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
    }
}
