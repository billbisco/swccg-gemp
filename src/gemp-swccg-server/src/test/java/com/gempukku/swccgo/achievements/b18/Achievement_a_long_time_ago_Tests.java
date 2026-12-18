package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * A Long Time Ago (a-long-time-ago), Game group, 3 points, Generic.
 * Catalog wording: "You win the game in your 15th turn or later."
 * <p>
 * Any win counts. The turn is the winner's own turn number when the game ends (GameState's latest turn number for
 * the winner). Turns pass for real: both players pass through every phase.
 */
public class Achievement_a_long_time_ago_Tests {
    private static final String ID = "a-long-time-ago";

    @Test
    public void ALongTimeAgoCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("A Long Time Ago", row.name());
        assertEquals("You win the game in your 15th turn or later.", row.description());
        assertEquals(3, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkWinsInItsTurn15AndEarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.DS, 8);
        scn.SkipToTurn(scn.DS, 15);
        assertEquals(15, scn.gameState().getPlayersLatestTurnNumber(scn.DS));

        GameTable.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("15", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightWinsInItsTurn15AndEarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.LS, 8);
        scn.SkipToTurn(scn.LS, 15);
        assertEquals(15, scn.gameState().getPlayersLatestTurnNumber(scn.LS));

        GameTable.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void WinningInTurn14DoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.DS, 8);
        scn.SkipToTurn(scn.DS, 14);
        assertEquals(14, scn.gameState().getPlayersLatestTurnNumber(scn.DS));

        GameTable.darkWins(scn);

        awards.AssertNobodyEarned(ID);
    }
}
