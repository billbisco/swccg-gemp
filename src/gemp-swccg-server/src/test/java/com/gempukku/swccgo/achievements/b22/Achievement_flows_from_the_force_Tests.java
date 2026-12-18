package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Flows From The Force (flows-from-the-force), Objectives group, 3 points, Light Side.
 * Catalog wording: "You complete Jedi Test #2 (A Jedi's Strength)."
 * <p>
 * Played by {@link JediTests}: A Jedi's Strength (Jedi Test #2) on Dagobah: Training Area targeting Yoda as mentor and Luke Skywalker
 * as apprentice. Completed when training destiny + 5 (one per Dagobah site) + 1 (Yoda) + Luke Skywalker's ability 4
 * &gt; 13.
 */
public class Achievement_flows_from_the_force_Tests {
    private static final String ID = "flows-from-the-force";

    @Test
    public void FlowsFromTheForceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Flows From The Force", row.name());
        assertEquals("You complete Jedi Test #2 (A Jedi's Strength).", row.description());
        assertEquals(3, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    /** 4 + 5 + 1 + 4 = 14 &gt; 13: the test is completed. */
    @Test
    public void LukeCompletingAJedisStrengthEarnsItForLightOnly() {
        var scn = JediTests.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        JediTests.setUp(scn, "test2", "training", "luke");
        JediTests.reachControlPhase(scn, 4);

        JediTests.attempt(scn, 2);

        JediTests.assertCompleted(scn, "test2");
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** 3 + 5 + 1 + 4 = 13, not more than 13: the attempt fails. */
    @Test
    public void ATotalOfThirteenFailsTheTestAndEarnsNothing() {
        var scn = JediTests.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        JediTests.setUp(scn, "test2", "training", "luke");
        JediTests.reachControlPhase(scn, 3);

        JediTests.attempt(scn, 2);

        JediTests.assertNotCompleted(scn, "test2");
        awards.AssertNobodyEarned(ID);
    }
}
