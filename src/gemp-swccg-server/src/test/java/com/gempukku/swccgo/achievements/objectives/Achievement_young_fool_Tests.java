package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Young Fool (young-fool), Objectives group, 3 points, Dark Side.
 * Catalog wording: "An opponent completes You Must Confront Vader."
 * <p>
 * Dark earns it when Light completes Jedi Test #6 (You Must Confront Vader) by winning its duel with Luke.
 * The game is played by {@link ConfrontVader}.
 */
public class Achievement_young_fool_Tests {
    private static final String ID = "young-fool";

    @Test
    public void YoungFoolCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Young Fool", row.name());
        assertEquals("An opponent completes You Must Confront Vader.", row.description());
        assertEquals(3, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void LukeWinningTheDuelCompletesTheTestAndEarnsItForDarkOnly() {
        var scn = ConfrontVader.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ConfrontVader.setUp(scn);

        ConfrontVader.lukeWins(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** The test is attempted but Vader wins the duel: not completed. */
    @Test
    public void LukeLosingTheDuelEarnsNothing() {
        var scn = ConfrontVader.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ConfrontVader.setUp(scn);

        ConfrontVader.vaderWins(scn);

        awards.AssertNobodyEarned(ID);
    }
}
