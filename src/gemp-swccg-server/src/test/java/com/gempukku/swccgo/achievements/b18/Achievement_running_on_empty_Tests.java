package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Running On Empty (running-on-empty), Game group, 3 points, Generic.
 * Catalog wording: "You win the game with an empty Reserve Deck."
 * <p>
 * Any win counts. The winner's Reserve Deck is emptied by activating all of it (GameTable has 30 Stormtroopers and
 * 30 Rebel Troopers in the decks).
 */
public class Achievement_running_on_empty_Tests {
    private static final String ID = "running-on-empty";

    @Test
    public void RunningOnEmptyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Running On Empty", row.name());
        assertEquals("You win the game with an empty Reserve Deck.", row.description());
        assertEquals(3, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkWinsWithAnEmptyReserveDeckAndEarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.DSActivateForceCheat(scn.GetDSReserveDeckCount());
        assertEquals(0, scn.GetDSReserveDeckCount());

        GameTable.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightWinsWithAnEmptyReserveDeckAndEarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.LSActivateForceCheat(scn.GetLSReserveDeckCount());
        assertEquals(0, scn.GetLSReserveDeckCount());

        GameTable.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void OneCardLeftInTheReserveDeckDoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.DSActivateForceCheat(scn.GetDSReserveDeckCount() - 1);
        assertEquals(1, scn.GetDSReserveDeckCount());

        GameTable.darkWins(scn);

        awards.AssertNobodyEarned(ID);
    }
}
