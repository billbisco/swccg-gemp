package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * They Made The Run (they-made-the-run), Ships and places, 1 point, Generic.
 * Catalog wording: "An opponent completes Rycar's Run and retrieves Force."
 * The mirror of Rycar's Run: Dark earns it when Light completes the run.
 */
public class Achievement_they_made_the_run_Tests {
    private static final String ID = "they-made-the-run";

    @Test
    public void TheyMadeTheRunCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("They Made The Run", row.name());
        assertEquals("An opponent completes Rycar's Run and retrieves Force.", row.description());
        assertEquals(1, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightCompletingTheRunEarnsItOnceForDarkOnly() {
        var scn = RycarsRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        RycarsRunHarness.deployAndReachTheBigOne(scn);

        RycarsRunHarness.returnToKessel(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheRunNotYetCompletedEarnsNothing() {
        var scn = RycarsRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        RycarsRunHarness.deployAndReachTheBigOne(scn);

        awards.AssertNobodyEarned(ID);
    }
}
