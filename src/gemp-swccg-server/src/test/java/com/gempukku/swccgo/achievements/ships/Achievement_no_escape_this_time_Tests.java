package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * No Escape This Time (no-escape-this-time), Ships and places, 1 point, Light Side.
 * Catalog wording: "Your Hoth system is blown away."
 * The Hoth system card belongs to Light, so Light earns it.
 */
public class Achievement_no_escape_this_time_Tests {
    private static final String ID = "no-escape-this-time";

    @Test
    public void NoEscapeThisTimeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("No Escape This Time", row.name());
        assertEquals("Your Hoth system is blown away.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void HothBlownAwayEarnsItForTheOwnerOnly() {
        var scn = CommencePrimaryIgnitionHarness.armed("hoth", "3_55", Title.Hoth);
        var awards = AchievementRecorder.attach(scn);

        CommencePrimaryIgnitionHarness.fire(scn, "hoth", 7, true);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AMissedShotAtHothEarnsNothing() {
        var scn = CommencePrimaryIgnitionHarness.armed("hoth", "3_55", Title.Hoth);
        var awards = AchievementRecorder.attach(scn);

        CommencePrimaryIgnitionHarness.fire(scn, "hoth", 6, false);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void Yavin4BlownAwayDoesNotEarnIt() {
        var scn = CommencePrimaryIgnitionHarness.armed("yavin", "1_135", Title.Yavin_4);
        var awards = AchievementRecorder.attach(scn);

        CommencePrimaryIgnitionHarness.fire(scn, "yavin", 7, true);

        awards.AssertNobodyEarned(ID);
    }
}
