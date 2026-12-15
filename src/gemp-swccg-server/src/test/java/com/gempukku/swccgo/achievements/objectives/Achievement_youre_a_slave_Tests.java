package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.achievements.objectives.ObjectiveTable.*;

/**
 * You're A Slave? (youre-a-slave), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your No Money, No Parts, No Deal! flips."
 * <p>
 * No Money, No Parts, No Deal!: "Flip this card if Watto present at Watto's Junkyard and you occupy Mos Espa."
 * The check runs whenever the table changes.
 */
public class Achievement_youre_a_slave_Tests {
    private static final String ID = "youre-a-slave";

    /** Tatooine: Watto's Junkyard with Watto, and Tatooine: Mos Espa. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("junkyard", "12_178");
                    put("mosespa", "11_93");
                    put("watto", "11_65");
                }},
                null,
                "12_180"); // No Money, No Parts, No Deal! / You're A Slave?
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetDSCard("objective"));
        scn.MoveLocationToTable(scn.GetDSCard("junkyard"));
        scn.MoveLocationToTable(scn.GetDSCard("mosespa"));
        scn.MoveCardsToLocation(scn.GetDSCard("junkyard"), scn.GetDSCard("watto"));
        // A Stormtrooper at Mos Espa: Dark occupies it.
        if (complete)
            scn.MoveCardsToLocation(scn.GetDSCard("mosespa"), scn.GetDSFiller(1));
    }

    @Test
    public void YoureASlaveCatalogRowIsCorrect() {
        assertCatalogRow(ID, "You're A Slave?", "Your No Money, No Parts, No Deal! flips.", 5, "Dark Side");
    }

    @Test
    public void WattoAtHisJunkyardAndMosEspaOccupiedFlipItAndEarnItForDarkOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, true);
        var objective = scn.GetDSCard("objective");
        assertNotFlipped(objective);

        // The next phase change is a table change, so the objective checks its flip condition.
        scn.SkipToPhase(Phase.CONTROL);

        assertFlipped(objective);
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** Watto is present at Watto's Junkyard, but Dark does not occupy Mos Espa. */
    @Test
    public void WattoAtHisJunkyardWithMosEspaEmptyDoesNotFlipIt() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, false);
        var objective = scn.GetDSCard("objective");

        scn.SkipToPhase(Phase.CONTROL);

        assertNotFlipped(objective);
        awards.AssertNobodyEarned(ID);
    }
}
