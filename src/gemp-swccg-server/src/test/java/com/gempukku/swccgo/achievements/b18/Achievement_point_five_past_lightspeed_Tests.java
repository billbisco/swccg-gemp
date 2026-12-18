package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Point Five Past Lightspeed (point-five-past-lightspeed), Game group, 3 points, Generic.
 * Catalog wording: "You win the game in your 10th turn or earlier."
 * <p>
 * Any win counts. The turn is the winner's own turn number when the game ends (GameState's latest turn number for
 * the winner). Turns pass for real: both players pass through every phase. The loser earns We're Doomed (were-doomed) at the same moment.
 */
public class Achievement_point_five_past_lightspeed_Tests {
    private static final String ID = "point-five-past-lightspeed";
    private static final String MIRROR = "were-doomed";

    @Test
    public void PointFivePastLightspeedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Point Five Past Lightspeed", row.name());
        assertEquals("You win the game in your 10th turn or earlier.", row.description());
        assertEquals(3, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkWinsInItsTurn10AndEarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.DS, 8);
        scn.SkipToTurn(scn.DS, 10);
        assertEquals(10, scn.gameState().getPlayersLatestTurnNumber(scn.DS));

        GameTable.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("10", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, MIRROR);
    }

    @Test
    public void LightWinsInItsTurn10AndEarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.LS, 8);
        scn.SkipToTurn(scn.LS, 10);
        assertEquals(10, scn.gameState().getPlayersLatestTurnNumber(scn.LS));

        GameTable.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, MIRROR);
    }

    @Test
    public void WinningInTurn11DoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.DS, 8);
        scn.SkipToTurn(scn.DS, 11);
        assertEquals(11, scn.gameState().getPlayersLatestTurnNumber(scn.DS));

        GameTable.darkWins(scn);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
    }
}
