package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.achievements.objectives.ObjectiveTable.*;
import static org.junit.Assert.assertEquals;

/**
 * Save You It Can (save-you-it-can), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your Mind What You Have Learned flips."
 * <p>
 * Mind What You Have Learned: "Flip this card when Luke completes Jedi Test #5." The objective is placed on table
 * (its startup text skipped); Luke completes Jedi Test #5 through the test's own text and the objective flips.
 * The game is played by {@link JediTestFive}.
 */
public class Achievement_save_you_it_can_Tests {
    private static final String ID = "save-you-it-can";

    @Test
    public void SaveYouItCanCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Save You It Can", row.name());
        assertEquals("Your Mind What You Have Learned flips.", row.description());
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

        assertFlipped(scn.GetLSCard("objective"));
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
