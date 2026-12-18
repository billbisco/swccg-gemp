package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Bled Dry (bled-dry), Force group, 3 points, Generic.
 * Catalog wording: "Your Force drains make an opponent lose 25 or more Force in one game."
 * <p>
 * Force lost to the player's Force drains, added up over the game (one Force per card lost). DrainTable: drains of 6 at
 * Alderaan, one per turn; the drained player pays from the Reserve Deck. Earned when the 25th Force is lost, win or
 * lose; the game does not have to end.
 */
public class Achievement_bled_dry_Tests {
    private static final String ID = "bled-dry";

    @Test
    public void BledDryCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bled Dry", row.name());
        assertEquals("Your Force drains make an opponent lose 25 or more Force in one game.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FiveDarkDrainsOfSixEarnItForDarkOnly() {
        var scn = DrainTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 6 + 6 + 6 + 6 + 6: the 25th Force is lost in the fifth drain.
        DrainTable.darkDrainsSixEachTurn(scn, 5);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("25", awards.Detail(scn.DS, ID));
        assertEquals(1, awards.Count(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FiveLightDrainsOfSixEarnItForLightOnly() {
        var scn = DrainTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        DrainTable.lightDrainsSixEachTurn(scn, 5);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("25", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FourDrainsOfSixDoNotEarnIt() {
        var scn = DrainTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 6 + 6 + 6 + 6 = 24, one short.
        DrainTable.darkDrainsSixEachTurn(scn, 4);

        awards.AssertNobodyEarned(ID);
    }
}
