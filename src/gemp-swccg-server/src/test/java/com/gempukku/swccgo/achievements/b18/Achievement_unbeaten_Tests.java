package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Unbeaten (unbeaten), Game group, 5 points, Generic.
 * Catalog wording: "You win the game without losing a battle."
 * <p>
 * Any win counts. A battle is lost when the game names its loser (GameTable: 2 Stormtroopers against 1 Rebel Trooper,
 * or 1 against 2, no battle destiny). A tie names no loser.
 */
public class Achievement_unbeaten_Tests {
    private static final String ID = "unbeaten";

    @Test
    public void UnbeatenCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Unbeaten", row.name());
        assertEquals("You win the game without losing a battle.", row.description());
        assertEquals(5, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkWinsABattleAndTheGameAndEarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.darkWinsABattle(scn, false);

        GameTable.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightWinsAfterNoBattleAndEarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkLosesABattleThenWinsAndDoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.darkLosesABattle(scn, false);

        GameTable.darkWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LightLosesABattleThenWinsAndDoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.darkWinsABattle(scn, false);

        GameTable.lightWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LightWinsABattleThenTheGameAndEarnsIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.darkLosesABattle(scn, false);

        GameTable.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
