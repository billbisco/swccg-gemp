package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * No Match For A Good Blaster (no-match-for-a-good-blaster), Game group, 3 points, Generic.
 * Catalog wording: "You win the game without playing an Interrupt."
 * <p>
 * Any win counts. Ommni Box (Dark) and The Bith Shuffle (Light) are Used Interrupts that shuffle a pile.
 */
public class Achievement_no_match_for_a_good_blaster_Tests {
    private static final String ID = "no-match-for-a-good-blaster";

    @Test
    public void NoMatchForAGoodBlasterCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("No Match For A Good Blaster", row.name());
        assertEquals("You win the game without playing an Interrupt.", row.description());
        assertEquals(3, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkWinsWithoutPlayingAnInterruptAndEarnsItForDarkOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightWinsWithoutPlayingAnInterruptAndEarnsItForLightOnly() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkPlaysOmmniBoxThenWinsAndDoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.darkPlaysOmmniBox(scn);

        GameTable.darkWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LightPlaysTheBithShuffleThenWinsAndDoesNotEarnIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.lightPlaysBithShuffle(scn);

        GameTable.lightWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OnlyTheLoserPlayedAnInterruptSoTheWinnerEarnsIt() {
        var scn = GameTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GameTable.darkPlaysOmmniBox(scn);

        GameTable.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
