package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.achievements.objectives.ObjectiveTable.*;
import static org.junit.Assert.assertEquals;

/**
 * I Will Make It Legal (i-will-make-it-legal), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your My Lord, Is That Legal? flips."
 * <p>
 * My Lord, Is That Legal?: "Flip this card if you have 3 senators (or 2 senators, at least 1 with a blockade
 * agenda) at Galactic Senate." Edcel Bar Gane (ambition) and Orn Free Taa (taxation, wealth) have no blockade
 * agenda; Tikkes is the third senator.
 */
public class Achievement_i_will_make_it_legal_Tests {
    private static final String ID = "i-will-make-it-legal";

    /** Coruscant: Galactic Senate and three Dark senators. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("senate", "12_167"); // Coruscant: Galactic Senate
                    put("edcel", "12_105"); // Edcel Bar Gane
                    put("orn", "12_113"); // Orn Free Taa
                    put("tikkes", "12_122"); // Tikkes
                }},
                null,
                "12_179"); // My Lord, Is That Legal? / I Will Make It Legal
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetDSCard("objective"));
        var senate = scn.GetDSCard("senate");
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, scn.GetDSCard("edcel"), scn.GetDSCard("orn"));
        if (complete)
            scn.MoveCardsToLocation(senate, scn.GetDSCard("tikkes"));
    }

    @Test
    public void IWillMakeItLegalCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Will Make It Legal", row.name());
        assertEquals("Your My Lord, Is That Legal? flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThreeSenatorsAtTheGalacticSenateFlipItAndEarnItForDarkOnly() {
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

    /** Two senators at the Galactic Senate, neither with a blockade agenda. */
    @Test
    public void TwoSenatorsWithoutABlockadeAgendaDoNotFlipIt() {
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
