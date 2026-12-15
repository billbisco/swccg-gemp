package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I Am A Jedi (i-am-a-jedi), Objectives group, 10 points, Light Side.
 * Catalog wording: "You complete You Must Confront Vader."
 * <p>
 * Light completes Jedi Test #6 (You Must Confront Vader) by winning its duel with Luke.
 * The game is played by {@link ConfrontVader}.
 */
public class Achievement_i_am_a_jedi_Tests {
    private static final String ID = "i-am-a-jedi";

    @Test
    public void IAmAJediCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Am A Jedi", row.name());
        assertEquals("You complete You Must Confront Vader.", row.description());
        assertEquals(10, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void LukeWinningTheDuelCompletesTheTestAndEarnsItForLightOnly() {
        var scn = ConfrontVader.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        ConfrontVader.setUp(scn);

        ConfrontVader.lukeWins(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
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
