package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Only What You Take With You (only-what-you-take-with-you), Objectives group, 5 points, Light Side.
 * Catalog wording: "You complete Jedi Test #3 (Domain Of Evil)."
 * <p>
 * Played by {@link JediTests}: Domain Of Evil (Jedi Test #3) on Dagobah: Jungle (attempted at the end of Light's turn) targeting Yoda as mentor and Luke Skywalker
 * as apprentice. Completed when training destiny + 5 (one per Dagobah site) + 1 (Yoda) + Luke Skywalker's ability 4
 * &gt; 14.
 */
public class Achievement_only_what_you_take_with_you_Tests {
    private static final String ID = "only-what-you-take-with-you";

    @Test
    public void OnlyWhatYouTakeWithYouCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Only What You Take With You", row.name());
        assertEquals("You complete Jedi Test #3 (Domain Of Evil).", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    /** 5 + 5 + 1 + 4 = 15 &gt; 14: the test is completed. */
    @Test
    public void LukeCompletingDomainOfEvilEarnsItForLightOnly() {
        var scn = JediTests.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        JediTests.setUp(scn, "test3", "jungle", "luke");
        JediTests.reachEndOfTurn(scn, 5);

        JediTests.attempt(scn, 3);

        JediTests.assertCompleted(scn, "test3");
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** 4 + 5 + 1 + 4 = 14, not more than 14: the attempt fails. */
    @Test
    public void ATotalOfFourteenFailsTheTestAndEarnsNothing() {
        var scn = JediTests.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        JediTests.setUp(scn, "test3", "jungle", "luke");
        JediTests.reachEndOfTurn(scn, 4);

        JediTests.attempt(scn, 3);

        JediTests.assertNotCompleted(scn, "test3");
        awards.AssertNobodyEarned(ID);
    }
}
