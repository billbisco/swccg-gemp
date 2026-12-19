package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Coming, Aunt Beru (coming-aunt-beru), People group, 3 points, Dark Side.
 * Catalog wording: "Your Luke? Luuuuke! makes a Rebel lost."
 * Cards and table: see {@link LuuuukeTable}.
 */
public class Achievement_coming_aunt_beru_Tests {
    private static final String ID = "coming-aunt-beru";

    @Test
    public void ComingAuntBeruCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Coming, Aunt Beru", row.name());
        assertEquals("Your Luke? Luuuuke! makes a Rebel lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void RebelGuardsForfeitReachesZeroAndItIsLostEarningItForDarkOnly() {
        var scn = LuuuukeTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Rebel Guard's forfeit 1 - 1 = 0: it is lost.
        LuuuukeTable.luuuukeTargets(scn, scn.GetLSCard("guard"));

        assertInZone(Zone.LOST_PILE, scn.GetLSCard("guard"));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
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
