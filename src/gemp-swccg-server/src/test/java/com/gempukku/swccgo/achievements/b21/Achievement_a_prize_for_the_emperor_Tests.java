package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * A Prize For The Emperor (a-prize-for-the-emperor), People group, 1 point, Light Side.
 * Catalog wording: "An opponent's The Emperor's Prize targets your Luke."
 * The inverse row of The Emperor's Prize. Cards and table: see {@link LukeTable}.
 */
public class Achievement_a_prize_for_the_emperor_Tests {
    private static final String ID = "a-prize-for-the-emperor";

    @Test
    public void APrizeForTheEmperorCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("A Prize For The Emperor", row.name());
        assertEquals("An opponent's The Emperor's Prize targets your Luke.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void EmperorsPrizeOnFrozenLukeEarnsItForLightOnly() {
        var scn = LukeTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        LukeTable.freeze(scn, scn.GetLSCard("luke"));
        assertTrue(scn.GetLSCard("luke").isFrozen());
        LukeTable.emperorsPrize(scn);

        assertTrue(scn.GetDSCard("prize").getZone().isInPlay());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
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
