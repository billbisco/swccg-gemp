package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Your Overconfidence Is Your Weakness (your-overconfidence-is-your-weakness), Game group, 5 points, Generic.
 * Catalog wording: "You win the game after an opponent's objective has flipped."
 * <p>
 * Any win counts. The objectives flip through their own text (ObjectiveFlips: Let Them Make The First Move for Dark,
 * Watch Your Step for Light). It counts that the opponent's objective flipped at some point in the game.
 */
public class Achievement_your_overconfidence_is_your_weakness_Tests {
    private static final String ID = "your-overconfidence-is-your-weakness";

    @Test
    public void YourOverconfidenceIsYourWeaknessCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Your Overconfidence Is Your Weakness", row.name());
        assertEquals("You win the game after an opponent's objective has flipped.", row.description());
        assertEquals(5, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightWinsAfterDarksObjectiveFlippedAndEarnsItForLightOnly() {
        var scn = ObjectiveFlips.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ObjectiveFlips.darkObjective(scn, true);

        GameTable.lightWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkWinsAfterLightsObjectiveFlippedAndEarnsItForDarkOnly() {
        var scn = ObjectiveFlips.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ObjectiveFlips.lightObjective(scn, true);

        GameTable.darkWins(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AnOpponentsObjectiveThatNeverFlippedDoesNotEarnIt() {
        var scn = ObjectiveFlips.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ObjectiveFlips.darkObjective(scn, false);

        GameTable.lightWins(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void WinningAfterYourOwnObjectiveFlippedDoesNotEarnIt() {
        var scn = ObjectiveFlips.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ObjectiveFlips.darkObjective(scn, true);

        GameTable.darkWins(scn);

        awards.AssertNobodyEarned(ID);
    }
}
