package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Quicker, Easier, More Seductive (quicker-easier-more-seductive), Game group, 5 points, Generic.
 * Catalog wording: "You win the game in your 5th turn or earlier."
 * <p>
 * Any win counts. The turn is the winner's own turn number when the game ends (GameState's latest turn number for
 * the winner). Turns pass for real: both players pass through every phase. The loser earns There's Always A Bigger Fish (theres-always-a-bigger-fish) at the same moment.
 */
public class Achievement_quicker_easier_more_seductive_Tests {
    private static final String ID = "quicker-easier-more-seductive";
    private static final String MIRROR = "theres-always-a-bigger-fish";

    @Test
    public void QuickerEasierMoreSeductiveCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Quicker, Easier, More Seductive", row.name());
        assertEquals("You win the game in your 5th turn or earlier.", row.description());
        assertEquals(5, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkWinsInItsTurn5AndEarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.DS, 5);
        assertEquals(5, scn.gameState().getPlayersLatestTurnNumber(scn.DS));

        GameTable.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("5", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, MIRROR);
    }

    @Test
    public void LightWinsInItsTurn5AndEarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.LS, 5);
        assertEquals(5, scn.gameState().getPlayersLatestTurnNumber(scn.LS));

        GameTable.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, MIRROR);
    }

    @Test
    public void WinningInTurn6DoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.DS, 6);
        assertEquals(6, scn.gameState().getPlayersLatestTurnNumber(scn.DS));

        GameTable.darkWins(scn);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
    }
}
