package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.achievements.objectives.ObjectiveTable.*;

/**
 * I Am A Jedi (i-am-a-jedi), Objectives group, 5 points, Light Side.
 * Catalog wording: "You complete You Must Confront Vader."
 * <p>
 * Light completes Jedi Test #6 (You Must Confront Vader) by winning its duel with Luke.
 * The game is played by {@link ConfrontVader}.
 */
public class Achievement_i_am_a_jedi_Tests {
    private static final String ID = "i-am-a-jedi";

    @Test
    public void IAmAJediCatalogRowIsCorrect() {
        assertCatalogRow(ID, "I Am A Jedi", "You complete You Must Confront Vader.", 5, "Light Side");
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
