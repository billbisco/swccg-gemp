package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * There's Always A Bigger Fish (theres-always-a-bigger-fish), Game group, 1 points, Generic.
 * Catalog wording: "You lose the game in an opponent's 5th turn or earlier."
 * <p>
 * The other side of Quicker, Easier, More Seductive (quicker-easier-more-seductive): you lose while the winner is on its 5th turn or earlier. Any loss counts.
 */
public class Achievement_theres_always_a_bigger_fish_Tests {
    private static final String ID = "theres-always-a-bigger-fish";

    @Test
    public void TheresAlwaysABiggerFishCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("There's Always A Bigger Fish", row.name());
        assertEquals("You lose the game in an opponent's 5th turn or earlier.", row.description());
        assertEquals(1, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LosingInDarksTurn5EarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.DS, 5);
        assertEquals(5, scn.gameState().getPlayersLatestTurnNumber(scn.DS));

        GameTable.darkWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LosingInLightsTurn5EarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.LS, 5);
        assertEquals(5, scn.gameState().getPlayersLatestTurnNumber(scn.LS));

        GameTable.lightWins(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LosingInTurn6DoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.LS, 6);
        assertEquals(6, scn.gameState().getPlayersLatestTurnNumber(scn.LS));

        GameTable.lightWins(scn);

        awards.AssertNobodyEarned(ID);
    }
}
