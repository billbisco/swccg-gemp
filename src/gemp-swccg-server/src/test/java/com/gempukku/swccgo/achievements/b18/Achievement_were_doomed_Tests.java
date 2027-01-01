package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * We're Doomed (were-doomed), Game group, 1 point, Generic.
 * Catalog wording: "You lose the game in an opponent's 10th turn or earlier."
 * <p>
 * <b>Retired</b> (21 Dec 2026): Bill found that most games end by turn 10, so nearly every loser would earn it. Its
 * partner Point Five Past Lightspeed now rewards a long hyperspeed jump instead. The catalog keeps the row flagged
 * {@code "retired": true} so awards stored before then still show; these tests prove a quick loss no longer earns it
 * (the loser still earns There's Always A Bigger Fish for a loss by the winner's 5th turn).
 */
public class Achievement_were_doomed_Tests {
    private static final String ID = "were-doomed";
    private static final String BIGGER_FISH = "theres-always-a-bigger-fish";

    @Test
    public void WereDoomedCatalogRowIsRetired() {
        var row = AchievementCatalog.allEntries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("We're Doomed", row.name());
        assertEquals("You lose the game in an opponent's 10th turn or earlier.", row.description());
        assertEquals(1, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
        assertTrue(row.retired());
        assertFalse(AchievementCatalog.ids().contains(ID));
    }

    @Test
    public void LosingInDarksTurn5NoLongerEarnsItButEarnsBiggerFish() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.DS, 5);
        assertEquals(5, scn.gameState().getPlayersLatestTurnNumber(scn.DS));

        GameTable.darkWins(scn);

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, BIGGER_FISH);
    }

    @Test
    public void LosingInLightsTurn10NoLongerEarnsIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToTurn(scn.LS, 8);
        scn.SkipToTurn(scn.LS, 10);
        assertEquals(10, scn.gameState().getPlayersLatestTurnNumber(scn.LS));

        GameTable.lightWins(scn);

        awards.AssertNobodyEarned(ID);
    }
}
