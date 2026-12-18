package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Empire Strikes Back (the-empire-strikes-back), Game group, 3 points, Generic.
 * Catalog wording: "You win the game after being behind by 10 or more Life Force."
 * <p>
 * Any win counts. "Behind" is checked at the end of each turn: Life Force (Reserve Deck + Force Pile + Used Pile) of
 * each player, compared, and the largest deficit each player has had is kept; the game end checks it once.
 * In Dark's first turn the trailing player's Life Force is put 10 (or 9) below the other's; the turn then ends for
 * real (Light's turn starts), and later the trailing player wins.
 */
public class Achievement_the_empire_strikes_back_Tests {
    private static final String ID = "the-empire-strikes-back";

    @Test
    public void TheEmpireStrikesBackCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Empire Strikes Back", row.name());
        assertEquals("You win the game after being behind by 10 or more Life Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkBehindBy10AtTheEndOfATurnThenWinsAndEarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        int lead = GameTable.lifeForce(scn, scn.LS);
        GameTable.leave(scn, scn.DS, lead - 10);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(10, GameTable.lifeForce(scn, scn.LS) - GameTable.lifeForce(scn, scn.DS));

        GameTable.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("10", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightBehindBy10AtTheEndOfATurnThenWinsAndEarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        int lead = GameTable.lifeForce(scn, scn.DS);
        GameTable.leave(scn, scn.LS, lead - 10);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(10, GameTable.lifeForce(scn, scn.DS) - GameTable.lifeForce(scn, scn.LS));

        GameTable.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BehindBy9ThenWinningDoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        int lead = GameTable.lifeForce(scn, scn.LS);
        GameTable.leave(scn, scn.DS, lead - 9);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(9, GameTable.lifeForce(scn, scn.LS) - GameTable.lifeForce(scn, scn.DS));

        GameTable.darkWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BehindBy10ButLosingDoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        int lead = GameTable.lifeForce(scn, scn.LS);
        GameTable.leave(scn, scn.DS, lead - 10);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(10, GameTable.lifeForce(scn, scn.LS) - GameTable.lifeForce(scn, scn.DS));

        GameTable.lightWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ADeficitThatNeverReachesTheEndOfATurnDoesNotCount() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Dark falls 10 behind during its turn, then wins before the turn ends.
        GameTable.leave(scn, scn.DS, GameTable.lifeForce(scn, scn.LS) - 10);

        GameTable.darkWins(scn);

        awards.AssertNobodyEarned(ID);
    }
}
