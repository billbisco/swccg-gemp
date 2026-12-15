package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Base One Is Gone (base-one-is-gone), Ships and places, 1 point, Light Side.
 * Catalog wording: "Your Yavin 4 is blown away."
 * The Yavin 4 system card belongs to Light, so Light earns it.
 */
public class Achievement_base_one_is_gone_Tests {
    private static final String ID = "base-one-is-gone";

    @Test
    public void BaseOneIsGoneCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Base One Is Gone", row.name());
        assertEquals("Your Yavin 4 is blown away.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void Yavin4BlownAwayEarnsItForTheOwnerOnly() {
        var scn = CommencePrimaryIgnitionHarness.armed("yavin", "1_135", Title.Yavin_4);
        var awards = AchievementRecorder.attach(scn);

        CommencePrimaryIgnitionHarness.fire(scn, "yavin", 7, true);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AMissedShotAtYavin4EarnsNothing() {
        var scn = CommencePrimaryIgnitionHarness.armed("yavin", "1_135", Title.Yavin_4);
        var awards = AchievementRecorder.attach(scn);

        CommencePrimaryIgnitionHarness.fire(scn, "yavin", 6, false);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void HothBlownAwayDoesNotEarnIt() {
        var scn = CommencePrimaryIgnitionHarness.armed("hoth", "3_55", Title.Hoth);
        var awards = AchievementRecorder.attach(scn);

        CommencePrimaryIgnitionHarness.fire(scn, "hoth", 7, true);

        awards.AssertNobodyEarned(ID);
    }
}
