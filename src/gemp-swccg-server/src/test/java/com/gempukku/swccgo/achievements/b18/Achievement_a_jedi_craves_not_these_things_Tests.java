package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * A Jedi Craves Not These Things (a-jedi-craves-not-these-things), Game group, 5 points, Generic.
 * Catalog wording: "You win the game without starting a battle."
 * <p>
 * Any win counts (DESIGN.md, "Concessions"). A battle counts once it is initiated, even a tie that ends with no damage
 * (GameTable.tieBattles: a Stormtrooper and a Rebel Trooper, power 1 against 1).
 */
public class Achievement_a_jedi_craves_not_these_things_Tests {
    private static final String ID = "a-jedi-craves-not-these-things";

    @Test
    public void AJediCravesNotTheseThingsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("A Jedi Craves Not These Things", row.name());
        assertEquals("You win the game without starting a battle.", row.description());
        assertEquals(5, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkWinsWithoutStartingABattleAndEarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightWinsWithoutStartingABattleAndEarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkStartsOneBattleThenWinsAndDoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.troopersFaceOffAtFiveSites(scn);
        GameTable.tieBattles(scn, scn.DS, 1);

        GameTable.darkWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OnlyTheLoserStartedABattleSoTheWinnerEarnsIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.troopersFaceOffAtFiveSites(scn);
        GameTable.tieBattles(scn, scn.DS, 1);

        GameTable.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AWinByConcessionEarnsIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.opponentConcedes(scn, scn.DS);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
