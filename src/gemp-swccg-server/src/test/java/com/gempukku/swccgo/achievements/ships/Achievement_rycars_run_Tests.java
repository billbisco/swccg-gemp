package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Rycar's Run (rycars-run), Ships and places, 5 points, Generic.
 * Catalog wording: "You complete Rycar's Run and retrieve Force."
 * Rycar's Run is a Light Side Utinni Effect, so only Light can make the run. Retrieving 2 Force is 2 results; the
 * run counts once.
 */
public class Achievement_rycars_run_Tests {
    private static final String ID = "rycars-run";

    @Test
    public void RycarsRunCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Rycar's Run", row.name());
        assertEquals("You complete Rycar's Run and retrieve Force.", row.description());
        assertEquals(5, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TheYwingCompletingTheRunEarnsItOnceForLightOnly() {
        var scn = RycarsRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        RycarsRunHarness.deployAndReachTheBigOne(scn);

        // Back at Kessel: X = 2 x 1 asteroid sector = 2 Force retrieved.
        RycarsRunHarness.returnToKessel(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ReachingTheBigOneWithoutComingBackEarnsNothing() {
        var scn = RycarsRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        RycarsRunHarness.deployAndReachTheBigOne(scn);

        assertEquals(3, scn.GetLSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
