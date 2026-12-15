package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.achievements.objectives.ObjectiveTable.*;
import static org.junit.Assert.assertEquals;

/**
 * It Is The Future You See (size-matters-not; renamed from Size Matters Not, Bill 15 Dec 2026), Objectives group, 5 points, Light Side.
 * Catalog wording: "You complete Jedi Test #5."
 * <p>
 * Light completes Jedi Test #5 (It Is The Future You See) with Luke as the apprentice.
 * The game is played by {@link JediTestFive}.
 */
public class Achievement_size_matters_not_Tests {
    private static final String ID = "size-matters-not";

    @Test
    public void SizeMattersNotCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("It Is The Future You See", row.name());
        assertEquals("You complete Jedi Test #5.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void LukeCompletingJediTestFiveEarnsItForLightOnly() {
        var scn = JediTestFive.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        JediTestFive.setUp(scn);

        JediTestFive.attempt(scn);
        JediTestFive.completeAtEndOfNextTurn(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** The test is being attempted, but the end of Light's next turn (when it completes) has not come yet. */
    @Test
    public void AnAttemptNotYetCompletedEarnsNothing() {
        var scn = JediTestFive.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        JediTestFive.setUp(scn);

        JediTestFive.attempt(scn);
        JediTestFive.reachNextTurnsDrawPhase(scn);

        assertNotFlipped(scn.GetLSCard("objective"));
        awards.AssertNobodyEarned(ID);
    }
}
