package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Answering The Call (answering-the-call), People group, 1 point, Light Side.
 * Catalog wording: "An opponent's Luke? Luuuuke! makes your Rebel lost."
 * The inverse row of Coming, Aunt Beru. Cards and table: see {@link LuuuukeTable}.
 */
public class Achievement_answering_the_call_Tests {
    private static final String ID = "answering-the-call";

    @Test
    public void AnsweringTheCallCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Answering The Call", row.name());
        assertEquals("An opponent's Luke? Luuuuke! makes your Rebel lost.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void RebelGuardsForfeitReachesZeroAndItIsLostEarningItForLightOnly() {
        var scn = LuuuukeTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Rebel Guard's forfeit 1 - 1 = 0: it is lost.
        LuuuukeTable.luuuukeTargets(scn, scn.GetLSCard("guard"));

        assertInZone(Zone.LOST_PILE, scn.GetLSCard("guard"));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void RebelTrooperWithForfeitLeftIsNotLostAndEarnsNothing() {
        var scn = LuuuukeTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Rebel Trooper's forfeit 2 - 1 = 1: it stays.
        LuuuukeTable.luuuukeTargets(scn, scn.GetLSCard("trooper"));

        assertEquals(1, scn.GetForfeit(scn.GetLSCard("trooper")));
        assertTrue(scn.GetLSCard("trooper").getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }
}
