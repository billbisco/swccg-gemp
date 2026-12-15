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
 * At Last We Will Have Revenge (at-last-we-will-have-revenge), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your Let Them Make The First Move flips."
 * <p>
 * Let Them Make The First Move: "Flip this card if an opponent's Jedi present at an interior Naboo battleground
 * site." Theed Palace Generator Core is interior with Light and Dark icons; Theed Palace Courtyard is exterior.
 */
public class Achievement_at_last_we_will_have_revenge_Tests {
    private static final String ID = "at-last-we-will-have-revenge";

    /** Naboo: Theed Palace Generator Core and Theed Palace Courtyard; Qui-Gon Jinn for Light. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>() {{
                    put("quigon", "11_10"); // Qui-Gon Jinn
                }},
                new HashMap<>() {{
                    put("core", "13_77"); // Naboo: Theed Palace Generator Core
                    put("courtyard", "12_172"); // Naboo: Theed Palace Courtyard
                }},
                null,
                "13_73"); // Let Them Make The First Move / At Last We Will Have Revenge
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetDSCard("objective"));
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        scn.MoveLocationToTable(scn.GetDSCard("courtyard"));
        // Interior battleground site for the flip; the exterior Courtyard for the near miss.
        scn.MoveCardsToLocation(scn.GetDSCard(complete ? "core" : "courtyard"), scn.GetLSCard("quigon"));
    }

    @Test
    public void AtLastWeWillHaveRevengeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("At Last We Will Have Revenge", row.name());
        assertEquals("Your Let Them Make The First Move flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void QuiGonPresentAtTheGeneratorCoreFlipsItAndEarnsItForDarkOnly() {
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

    /** Qui-Gon is at a Naboo battleground site, but an exterior one. */
    @Test
    public void QuiGonAtTheExteriorCourtyardDoesNotFlipIt() {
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
