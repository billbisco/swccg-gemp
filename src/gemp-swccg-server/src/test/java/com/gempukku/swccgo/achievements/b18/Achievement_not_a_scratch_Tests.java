package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Not A Scratch (not-a-scratch), Game group, 5 points, Generic.
 * Catalog wording: "You win the game without any of your characters, vehicles or starships being lost, forfeited, captured or placed out of play."
 * <p>
 * Any win counts. GameTable's battles: the loser pays 1 battle damage by forfeiting its trooper (the trooper is lost)
 * or from the Reserve Deck (no card leaves the table).
 */
public class Achievement_not_a_scratch_Tests {
    private static final String ID = "not-a-scratch";

    @Test
    public void NotAScratchCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Not A Scratch", row.name());
        assertEquals("You win the game without any of your characters, vehicles or starships being lost, forfeited, captured or placed out of play.", row.description());
        assertEquals(5, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkWinsAfterForcingLightToForfeitAndEarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.darkWinsABattle(scn, true);

        GameTable.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightWinsAfterDarkForfeitsAndEarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.darkLosesABattle(scn, true);

        GameTable.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkForfeitsItsStormtrooperThenWinsAndDoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.darkLosesABattle(scn, true);

        GameTable.darkWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LightForfeitsItsRebelTrooperThenWinsAndDoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.darkWinsABattle(scn, true);

        GameTable.lightWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DamagePaidFromTheReserveDeckKeepsIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Dark loses its battle but pays from the Reserve Deck: its Stormtrooper stays on the table.
        GameTable.darkLosesABattle(scn, false);

        GameTable.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
    }
}
