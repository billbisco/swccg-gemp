package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Rebels Are There (the-rebels-are-there), Ships and places, 5 points, Dark Side.
 * Catalog wording: "You blow away the Hoth system with Commence Primary Ignition."
 */
public class Achievement_the_rebels_are_there_Tests {
    private static final String ID = "the-rebels-are-there";

    @Test
    public void TheRebelsAreThereCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Rebels Are There", row.name());
        assertEquals("You blow away the Hoth system with Commence Primary Ignition.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void BlowingAwayHothWithCommencePrimaryIgnitionEarnsItForDarkSideOnly() {
        var scn = CommencePrimaryIgnitionHarness.armed("hoth", "3_55", Title.Hoth);
        var awards = AchievementRecorder.attach(scn);

        CommencePrimaryIgnitionHarness.fire(scn, "hoth", 7, true);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AShotThatTotalsEightDoesNotBlowAwayHoth() {
        var scn = CommencePrimaryIgnitionHarness.armed("hoth", "3_55", Title.Hoth);
        var awards = AchievementRecorder.attach(scn);

        // 6 + 2 - 0 = 8, not more than 8.
        CommencePrimaryIgnitionHarness.fire(scn, "hoth", 6, false);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BlowingAwayYavin4WithTheSameCardDoesNotEarnIt() {
        var scn = CommencePrimaryIgnitionHarness.armed("yavin", "1_135", Title.Yavin_4);
        var awards = AchievementRecorder.attach(scn);

        CommencePrimaryIgnitionHarness.fire(scn, "yavin", 7, true);

        awards.AssertNobodyEarned(ID);
    }
}
