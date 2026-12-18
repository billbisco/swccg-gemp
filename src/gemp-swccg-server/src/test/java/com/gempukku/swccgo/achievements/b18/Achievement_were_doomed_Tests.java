package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * We're Doomed (were-doomed), Game group, 1 points, Generic.
 * Catalog wording: "You lose the game in an opponent's 10th turn or earlier."
 * <p>
 * The other side of Point Five Past Lightspeed (point-five-past-lightspeed): you lose while the winner is on its 10th turn or earlier. Any loss counts.
 */
public class Achievement_were_doomed_Tests {
    private static final String ID = "were-doomed";

    @Test
    public void WereDoomedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("We're Doomed", row.name());
        assertEquals("You lose the game in an opponent's 10th turn or earlier.", row.description());
        assertEquals(1, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LosingInDarksTurn10EarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.DS, 8);
        scn.SkipToTurn(scn.DS, 10);
        assertEquals(10, scn.gameState().getPlayersLatestTurnNumber(scn.DS));

        GameTable.darkWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LosingInLightsTurn10EarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.LS, 8);
        scn.SkipToTurn(scn.LS, 10);
        assertEquals(10, scn.gameState().getPlayersLatestTurnNumber(scn.LS));

        GameTable.lightWins(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LosingInTurn11DoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.LS, 8);
        scn.SkipToTurn(scn.LS, 11);
        assertEquals(11, scn.gameState().getPlayersLatestTurnNumber(scn.LS));

        GameTable.lightWins(scn);

        awards.AssertNobodyEarned(ID);
    }
}
