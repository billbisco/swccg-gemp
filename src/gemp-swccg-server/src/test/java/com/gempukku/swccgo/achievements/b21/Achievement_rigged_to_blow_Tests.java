package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Rigged To Blow (rigged-to-blow), Plays group, 3 points, Dark Side.
 * Catalog wording: "Your Program Trap explodes and makes an opponent's character lost."
 * Cards and table: see {@link TrapTable}. Dark's own Vader and Septoid are lost too; only the opponent's Luke counts.
 */
public class Achievement_rigged_to_blow_Tests {
    private static final String ID = "rigged-to-blow";

    @Test
    public void RiggedToBlowCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Rigged To Blow", row.name());
        assertEquals("Your Program Trap explodes and makes an opponent's character lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TrapExplodesAndLukeIsLostEarningItForDarkOnly() {
        var scn = TrapTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Destiny 2 + 1 = 3, the number of characters at the site.
        TrapTable.darkDrawsBattleDestiny(scn, 2);
        TrapTable.trapExplodes(scn);

        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("septoid"));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DestinyOfFourDoesNotExplodeAndForfeitingLukeEarnsNothing() {
        var scn = TrapTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Destiny 3 + 1 = 4: no match with 3 characters.
        TrapTable.darkDrawsBattleDestiny(scn, 3);
        TrapTable.lukeIsForfeited(scn);

        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"));
        assertTrue(scn.GetDSCard("septoid").getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }
}
