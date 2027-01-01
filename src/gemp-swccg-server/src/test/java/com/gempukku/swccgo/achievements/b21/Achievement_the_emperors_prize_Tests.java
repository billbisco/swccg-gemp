package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The Emperor's Prize (the-emperors-prize), People group, 5 points, Dark Side.
 * Catalog wording: "Your The Emperor's Prize targets an opponent's Luke."
 * Cards and table: see {@link LukeTable}.
 */
public class Achievement_the_emperors_prize_Tests {
    private static final String ID = "the-emperors-prize";

    @Test
    public void TheEmperorSPrizeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Emperor's Prize", row.name());
        assertEquals("Your The Emperor's Prize targets an opponent's Luke.", row.description());
        assertEquals(5, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void EmperorsPrizeOnFrozenLukeEarnsItForDarkOnly() {
        var scn = LukeTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        LukeTable.freeze(scn, scn.GetLSCard("luke"));
        assertTrue(scn.GetLSCard("luke").isFrozen());
        LukeTable.emperorsPrize(scn);

        assertTrue(scn.GetDSCard("prize").getZone().isInPlay());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FreezingHanInsteadOfLukeLeavesTheEmperorsPrizeInHandAndEarnsNothing() {
        var scn = LukeTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        LukeTable.freeze(scn, scn.GetLSCard("han"));
        assertTrue(scn.GetLSCard("han").isFrozen());
        // The Emperor's Prize needs Luke just 'frozen': it may not be deployed.
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("prize")));
        scn.DSPass();
        LukeTable.loseEightForce(scn);

        awards.AssertNobodyEarned(ID);
    }
}
