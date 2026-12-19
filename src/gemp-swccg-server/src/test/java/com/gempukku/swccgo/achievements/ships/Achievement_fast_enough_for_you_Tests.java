package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Fast Enough For You (fast-enough-for-you), Ships and places, 5 points, Generic.
 * Catalog wording: "You complete a Kessel Run and retrieve Force."
 * Kessel Run is a Light Side Utinni Effect, so only Light can make the run. Retrieving 3 Force is 3 results; the
 * run counts once.
 */
public class Achievement_fast_enough_for_you_Tests {
    private static final String ID = "fast-enough-for-you";

    @Test
    public void FastEnoughForYouCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fast Enough For You", row.name());
        assertEquals("You complete a Kessel Run and retrieve Force.", row.description());
        assertEquals(5, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void HanCompletingTheKesselRunEarnsItOnceForLightOnly() {
        var scn = KesselRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        KesselRunHarness.deployRun(scn);
        KesselRunHarness.reachKesselSafely(scn);

        // Back at Hoth: X = 8 - 5 = 3 Force retrieved.
        KesselRunHarness.returnToHoth(scn);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("kesselRun").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ReachingKesselWithoutComingBackEarnsNothing() {
        var scn = KesselRunHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        KesselRunHarness.deployRun(scn);

        KesselRunHarness.reachKesselSafely(scn);

        assertEquals(4, scn.GetLSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
