package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Booby-Trapped (booby-trapped), Plays group, 1 point, Light Side.
 * Catalog wording: "Your character is lost when an opponent's Program Trap explodes."
 * The inverse row of Rigged To Blow. Cards and table: see {@link TrapTable}.
 */
public class Achievement_booby_trapped_Tests {
    private static final String ID = "booby-trapped";

    @Test
    public void BoobyTrappedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Booby-Trapped", row.name());
        assertEquals("Your character is lost when an opponent's Program Trap explodes.", row.description());
        assertEquals(1, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TrapExplodesAndLukeIsLostEarningItForLightOnly() {
        var scn = TrapTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Destiny 2 + 1 = 3, the number of characters at the site.
        TrapTable.darkDrawsBattleDestiny(scn, 2);
        TrapTable.trapExplodes(scn);

        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("septoid"));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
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
