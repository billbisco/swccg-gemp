package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Everything Is Proceeding As I Have Foreseen (everything-is-proceeding-as-i-have-foreseen), Game group, 3 points, Generic.
 * Catalog wording: "You win the game with your objective on its flipped side."
 * <p>
 * Any win counts. The objectives flip through their own text (ObjectiveFlips: Let Them Make The First Move flips to At
 * Last We Will Have Revenge, Watch Your Step to This Place Can Be A Little Rough). The winner's objective must be on its
 * back side when the game ends.
 */
public class Achievement_everything_is_proceeding_as_i_have_foreseen_Tests {
    private static final String ID = "everything-is-proceeding-as-i-have-foreseen";

    @Test
    public void EverythingIsProceedingAsIHaveForeseenCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Everything Is Proceeding As I Have Foreseen", row.name());
        assertEquals("You win the game with your objective on its flipped side.", row.description());
        assertEquals(3, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkWinsWithItsObjectiveFlippedAndEarnsItForDarkOnly() {
        var scn = ObjectiveFlips.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ObjectiveFlips.darkObjective(scn, true);

        GameTable.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("At Last We Will Have Revenge", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightWinsWithItsObjectiveFlippedAndEarnsItForLightOnly() {
        var scn = ObjectiveFlips.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ObjectiveFlips.lightObjective(scn, true);

        GameTable.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void WinningWithTheObjectiveOnItsFrontSideDoesNotEarnIt() {
        var scn = ObjectiveFlips.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ObjectiveFlips.darkObjective(scn, false);

        GameTable.darkWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LosingWithYourObjectiveFlippedDoesNotEarnIt() {
        var scn = ObjectiveFlips.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ObjectiveFlips.darkObjective(scn, true);

        GameTable.lightWins(scn);

        awards.AssertNobodyEarned(ID);
    }
}
