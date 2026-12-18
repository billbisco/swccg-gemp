package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Wars Not Make One Great (wars-not-make-one-great), Objectives group, 3 points, Light Side.
 * Catalog wording: "You complete Jedi Test #1 (Great Warrior)."
 * <p>
 * Played by {@link JediTests}: Great Warrior (Jedi Test #1) on Dagobah: Yoda's Hut targeting Yoda as mentor and Luke Skywalker
 * as apprentice. Completed when training destiny + 5 (one per Dagobah site) + 1 (Yoda) + Luke Skywalker's ability 4
 * &gt; 12.
 */
public class Achievement_wars_not_make_one_great_Tests {
    private static final String ID = "wars-not-make-one-great";

    @Test
    public void WarsNotMakeOneGreatCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Wars Not Make One Great", row.name());
        assertEquals("You complete Jedi Test #1 (Great Warrior).", row.description());
        assertEquals(3, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    /** 3 + 5 + 1 + 4 = 13 &gt; 12: the test is completed. */
    @Test
    public void LukeCompletingGreatWarriorEarnsItForLightOnly() {
        var scn = JediTests.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        JediTests.setUp(scn, "test1", "hut", "luke");
        JediTests.reachControlPhase(scn, 3);

        JediTests.attempt(scn, 1);

        JediTests.assertCompleted(scn, "test1");
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** 2 + 5 + 1 + 4 = 12, not more than 12: the attempt fails. */
    @Test
    public void ATotalOfTwelveFailsTheTestAndEarnsNothing() {
        var scn = JediTests.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        JediTests.setUp(scn, "test1", "hut", "luke");
        JediTests.reachControlPhase(scn, 2);

        JediTests.attempt(scn, 1);

        JediTests.assertNotCompleted(scn, "test1");
        awards.AssertNobodyEarned(ID);
    }
}
