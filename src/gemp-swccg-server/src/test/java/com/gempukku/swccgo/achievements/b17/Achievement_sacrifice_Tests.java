package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Sacrifice (sacrifice), Force group, 3 points, Generic.
 * Catalog wording: "3 or more of your characters are out of play."
 * <p>
 * Characters placed out of play by their own player's cards (see SacrificeTable). Counted from the moments the game
 * reports, so cards set aside before the game do not count.
 */
public class Achievement_sacrifice_Tests {
    private static final String ID = "sacrifice";

    @Test
    public void SacrificeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Sacrifice", row.name());
        assertEquals("3 or more of your characters are out of play.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeNobleSacrificesEarnItForLightOnly() {
        var scn = SacrificeTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SacrificeTable.lightNobleSacrifices(scn, 3);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("3", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThreeGarrisonsPlacedOutOfPlayEarnItForDarkOnly() {
        var scn = SacrificeTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SacrificeTable.darkGarrisonsAtEndOfTurn(scn, SacrificeTable.SACRIFICE, SacrificeTable.SACRIFICE, SacrificeTable.SACRIFICE);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoNobleSacrificesDoNotEarnIt() {
        var scn = SacrificeTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SacrificeTable.lightNobleSacrifices(scn, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoGarrisonsOutOfPlayAndOneMaintainedDoNotEarnIt() {
        var scn = SacrificeTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SacrificeTable.darkGarrisonsAtEndOfTurn(scn, SacrificeTable.SACRIFICE, SacrificeTable.MAINTAIN, SacrificeTable.SACRIFICE);

        awards.AssertNobodyEarned(ID);
    }
}
