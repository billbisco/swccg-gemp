package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Twelve Parsecs (twelve-parsecs), Objectives group, 5 points, Light Side.
 * Catalog wording: "You complete 2 Kessel Runs in one game."
 * <p>
 * Played by {@link KesselRuns}. Kessel Run is a Light Side Utinni Effect, so only Light can make the run. A run
 * counts when it is completed (the game's "Kessel Run is 'completed'"), on the starship's return.
 */
public class Achievement_twelve_parsecs_Tests {
    private static final String ID = "twelve-parsecs";

    @Test
    public void TwelveParsecsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Twelve Parsecs", row.name());
        assertEquals("You complete 2 Kessel Runs in one game.", row.description());
        assertEquals(5, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void HanCompletingTwoKesselRunsEarnsItOnceForLightOnly() {
        var scn = KesselRuns.ready();
        var awards = AchievementRecorder.attach(scn);
        KesselRuns.firstRun(scn);
        awards.AssertNotEarned(scn.LS, ID);

        KesselRuns.deploySecondRun(scn);
        KesselRuns.reachKessel(scn);
        KesselRuns.returnToHoth(scn, "kesselRun2");

        // X = 3 again: both cards left in the Lost Pile are retrieved; the second Kessel Run is lost.
        assertEquals(1, scn.GetLSLostPileCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    /** One run completed and the second only at Kessel: the second is not completed yet. */
    @Test
    public void OneCompletedRunAndOneUnderwayDoNotEarnIt() {
        var scn = KesselRuns.ready();
        var awards = AchievementRecorder.attach(scn);
        KesselRuns.firstRun(scn);

        KesselRuns.deploySecondRun(scn);
        KesselRuns.reachKessel(scn);

        assertEquals(2, scn.GetLSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
