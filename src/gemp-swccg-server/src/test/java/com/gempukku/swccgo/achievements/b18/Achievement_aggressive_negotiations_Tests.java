package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Aggressive Negotiations (aggressive-negotiations), Battle group, 10 points, Generic.
 * Catalog wording: "You start 15 or more battles in one game."
 * <p>
 * A player may start one battle per site per turn, so the battles are spread over turns: GameTable puts a
 * Stormtrooper and a Rebel Trooper (power 1 against 1) at each of five sites, and each battle is a tie with no damage.
 * Earned at the 15th battle started, win or lose.
 */
public class Achievement_aggressive_negotiations_Tests {
    private static final String ID = "aggressive-negotiations";

    @Test
    public void AggressiveNegotiationsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Aggressive Negotiations", row.name());
        assertEquals("You start 15 or more battles in one game.", row.description());
        assertEquals(10, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkStartsFifteenBattlesOverThreeTurnsAndEarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.troopersFaceOffAtFiveSites(scn);
        GameTable.tieBattles(scn, scn.DS, 5);
        scn.SkipToDSTurn();
        GameTable.tieBattles(scn, scn.DS, 5);
        scn.SkipToDSTurn();
        GameTable.tieBattles(scn, scn.DS, 4);
        awards.AssertNotEarned(scn.DS, ID);

        // The 15th battle, in Dark's fourth turn.
        scn.SkipToDSTurn();
        GameTable.tieBattles(scn, scn.DS, 1);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("15", awards.Detail(scn.DS, ID));
        assertEquals(1, awards.Count(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightStartsFifteenBattlesOverThreeTurnsAndEarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.troopersFaceOffAtFiveSites(scn);
        for (int turn = 0; turn < 3; turn++) {
            scn.SkipToLSTurn();
            GameTable.tieBattles(scn, scn.LS, 5);
        }

        awards.AssertEarned(scn.LS, ID);
        assertEquals("15", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FourteenBattlesDoNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.troopersFaceOffAtFiveSites(scn);
        GameTable.tieBattles(scn, scn.DS, 5);
        scn.SkipToDSTurn();
        GameTable.tieBattles(scn, scn.DS, 5);
        scn.SkipToDSTurn();
        GameTable.tieBattles(scn, scn.DS, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BothPlayersStartingBattlesDoNotAddUp() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.troopersFaceOffAtFiveSites(scn);
        // 10 by Dark and 5 by Light: 15 battles in the game, but no player started 15.
        GameTable.tieBattles(scn, scn.DS, 5);
        scn.SkipToLSTurn();
        GameTable.tieBattles(scn, scn.LS, 5);
        scn.SkipToDSTurn();
        GameTable.tieBattles(scn, scn.DS, 5);

        awards.AssertNobodyEarned(ID);
    }
}
