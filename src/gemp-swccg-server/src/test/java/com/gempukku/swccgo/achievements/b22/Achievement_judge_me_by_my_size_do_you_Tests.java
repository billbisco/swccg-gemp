package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Judge Me By My Size, Do You? (judge-me-by-my-size-do-you), Objectives group, 5 points, Light Side.
 * Catalog wording: "You complete Jedi Test #4 (Size Matters Not)."
 * <p>
 * Played by {@link JediTests}: Size Matters Not (Jedi Test #4) on Dagobah: Swamp targeting Yoda as mentor and Luke Skywalker
 * as apprentice. Completed when training destiny + 5 (one per Dagobah site) + 1 (Yoda) + Luke Skywalker's ability 4
 * &gt; 15.
 */
public class Achievement_judge_me_by_my_size_do_you_Tests {
    private static final String ID = "judge-me-by-my-size-do-you";

    @Test
    public void JudgeMeByMySizeDoYouCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Judge Me By My Size, Do You?", row.name());
        assertEquals("You complete Jedi Test #4 (Size Matters Not).", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    /** 6 + 5 + 1 + 4 = 16 &gt; 15: the test is completed. */
    @Test
    public void LukeCompletingSizeMattersNotEarnsItForLightOnly() {
        var scn = JediTests.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        JediTests.setUp(scn, "test4", "swamp", "luke");
        JediTests.reachControlPhase(scn, 6);

        JediTests.attempt(scn, 4);

        JediTests.assertCompleted(scn, "test4");
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** 5 + 5 + 1 + 4 = 15, not more than 15: the attempt fails. */
    @Test
    public void ATotalOfFifteenFailsTheTestAndEarnsNothing() {
        var scn = JediTests.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        JediTests.setUp(scn, "test4", "swamp", "luke");
        JediTests.reachControlPhase(scn, 5);

        JediTests.attempt(scn, 4);

        JediTests.assertNotCompleted(scn, "test4");
        awards.AssertNobodyEarned(ID);
    }
}
