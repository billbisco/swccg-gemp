package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Failure At The Cave (failure-at-the-cave), Plays group, 3 points, Dark Side.
 * Catalog wording: "Your Failure At The Cave suspends an opponent's Jedi Test, or an opponent fails a Jedi Test while your Broken Concentration is on table."
 * Cards and table: see {@link CaveTable}. A failed attempt is reported by the Jedi Test card itself (fact
 * "jedi-test-failed", Jedi Tests #1 to #4).
 * Failure At The Cave can only target an apprentice, so it always has a Jedi Test to suspend; the near miss is a
 * failed Jedi Test without Broken Concentration.
 */
public class Achievement_failure_at_the_cave_Tests {
    private static final String ID = "failure-at-the-cave";

    @Test
    public void FailureAtTheCaveCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Failure At The Cave", row.name());
        assertEquals("Your Failure At The Cave suspends an opponent's Jedi Test, or an opponent fails a Jedi Test while your Broken Concentration is on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void FailureAtTheCaveSuspendsGreatWarriorEarningItForDarkOnly() {
        var scn = CaveTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CaveTable.greatWarriorOnTheCave(scn);
        CaveTable.failureAtTheCaveOnLuke(scn);

        assertEquals(scn.GetLSCard("luke"), scn.GetLSCard("warrior").getTargetedCard(scn.gameState(), TargetId.JEDI_TEST_APPRENTICE));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LukeFailsJediTestOneUnderBrokenConcentrationEarningItForDarkOnly() {
        var scn = CaveTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("broken"));
        CaveTable.greatWarriorOnTheCave(scn);
        CaveTable.lukeFailsJediTestOne(scn);

        assertTrue(scn.GetLSCard("warrior").getZone().isInPlay());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LukeFailsJediTestOneWithoutBrokenConcentrationEarnsNothing() {
        var scn = CaveTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CaveTable.greatWarriorOnTheCave(scn);
        CaveTable.lukeFailsJediTestOne(scn);

        assertTrue(scn.GetLSCard("warrior").getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }
}
