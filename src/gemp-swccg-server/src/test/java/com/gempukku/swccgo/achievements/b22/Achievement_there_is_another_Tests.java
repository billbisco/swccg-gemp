package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * There Is Another (there-is-another), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your character other than Luke or Leia completes a Jedi Test."
 * <p>
 * Played by {@link JediTests}: Great Warrior (Jedi Test #1) on Dagobah: Yoda's Hut targeting Yoda as mentor. Great
 * Warrior's apprentice may be any non-droid, non-Jedi character of lower ability than the mentor: here Han Solo
 * (ability 3), or Luke Skywalker for the near miss. Completed when training destiny + 5 (one per Dagobah site) + 1
 * (Yoda) + the apprentice's ability &gt; 12.
 */
public class Achievement_there_is_another_Tests {
    private static final String ID = "there-is-another";

    @Test
    public void ThereIsAnotherCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("There Is Another", row.name());
        assertEquals("Your character other than Luke or Leia completes a Jedi Test.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Han: 4 + 5 + 1 + 3 = 13 &gt; 12. */
    @Test
    public void HanCompletingGreatWarriorEarnsItForLightOnly() {
        var scn = JediTests.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        JediTests.setUp(scn, "test1", "hut", "han");
        JediTests.reachControlPhase(scn, 4);

        JediTests.attempt(scn, 1);

        JediTests.assertCompleted(scn, "test1");
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** Luke: 3 + 5 + 1 + 4 = 13 &gt; 12. The test is completed, but by Luke. */
    @Test
    public void LukeCompletingGreatWarriorDoesNotEarnIt() {
        var scn = JediTests.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        JediTests.setUp(scn, "test1", "hut", "luke");
        JediTests.reachControlPhase(scn, 3);

        JediTests.attempt(scn, 1);

        JediTests.assertCompleted(scn, "test1");
        awards.AssertEarned(scn.LS, "wars-not-make-one-great");
        awards.AssertNobodyEarned(ID);
    }

    /** Han: 3 + 5 + 1 + 3 = 12, not more than 12: Han attempts the test but does not complete it. */
    @Test
    public void HanFailingGreatWarriorEarnsNothing() {
        var scn = JediTests.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        JediTests.setUp(scn, "test1", "hut", "han");
        JediTests.reachControlPhase(scn, 3);

        JediTests.attempt(scn, 1);

        JediTests.assertNotCompleted(scn, "test1");
        awards.AssertNobodyEarned(ID);
    }
}
