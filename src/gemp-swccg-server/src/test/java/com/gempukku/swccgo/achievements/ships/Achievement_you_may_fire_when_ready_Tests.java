package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * You May Fire When Ready (you-may-fire-when-ready), Ships and places, 5 points, Dark Side.
 * Catalog wording: "You blow away Yavin 4 with Commence Primary Ignition."
 */
public class Achievement_you_may_fire_when_ready_Tests {
    private static final String ID = "you-may-fire-when-ready";

    @Test
    public void YouMayFireWhenReadyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("You May Fire When Ready", row.name());
        assertEquals("You blow away Yavin 4 with Commence Primary Ignition.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void BlowingAwayYavin4WithCommencePrimaryIgnitionEarnsItForDarkSideOnly() {
        var scn = CommencePrimaryIgnitionHarness.armed("yavin", "1_135", Title.Yavin_4);
        var awards = AchievementRecorder.attach(scn);

        CommencePrimaryIgnitionHarness.fire(scn, "yavin", 7, true);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AShotThatTotalsEightDoesNotBlowAwayYavin4() {
        var scn = CommencePrimaryIgnitionHarness.armed("yavin", "1_135", Title.Yavin_4);
        var awards = AchievementRecorder.attach(scn);

        CommencePrimaryIgnitionHarness.fire(scn, "yavin", 6, false);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BlowingAwayHothWithTheSameCardDoesNotEarnIt() {
        var scn = CommencePrimaryIgnitionHarness.armed("hoth", "3_55", Title.Hoth);
        var awards = AchievementRecorder.attach(scn);

        CommencePrimaryIgnitionHarness.fire(scn, "hoth", 7, true);

        awards.AssertNobodyEarned(ID);
    }
}
