package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.achievements.objectives.ObjectiveTable.*;
import static org.junit.Assert.assertEquals;

/**
 * Must Not Become a Jedi (must-not-become-a-jedi), Objectives group, 1 point, Dark Side.
 * Catalog wording: "Your opponent completes Jedi Test #5."
 * <p>
 * Dark earns it when Light completes Jedi Test #5 (It Is The Future You See) with Luke as the apprentice.
 * The game is played by {@link JediTestFive}.
 */
public class Achievement_must_not_become_a_jedi_Tests {
    private static final String ID = "must-not-become-a-jedi";

    @Test
    public void MustNotBecomeAJediCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Must Not Become a Jedi", row.name());
        assertEquals("Your opponent completes Jedi Test #5.", row.description());
        assertEquals(1, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void LukeCompletingJediTestFiveEarnsItForDarkOnly() {
        var scn = JediTestFive.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        JediTestFive.setUp(scn);

        JediTestFive.attempt(scn);
        JediTestFive.completeAtEndOfNextTurn(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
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
