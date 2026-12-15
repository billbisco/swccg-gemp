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
 * In Complete Control (in-complete-control), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your Invasion flips."
 * <p>
 * Invasion: "Flip this card if you control Theed Palace Throne Room (with a Neimoidian there) and Naboo system."
 * Obsidian 7 (permanent pilot) gives Dark presence at the Naboo system.
 */
public class Achievement_in_complete_control_Tests {
    private static final String ID = "in-complete-control";

    /** Naboo system, Naboo: Theed Palace Throne Room, Nute Gunray (Neimoidian) and Obsidian 7. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("naboo", "12_169"); // Naboo
                    put("throne", "12_174"); // Naboo: Theed Palace Throne Room
                    put("nute", "14_81"); // Nute Gunray, Neimoidian Viceroy
                    put("obsidian", "5_175"); // Obsidian 7
                }},
                null,
                "14_113"); // Invasion / In Complete Control
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetDSCard("objective"));
        var naboo = scn.GetDSCard("naboo");
        var throne = scn.GetDSCard("throne");
        scn.MoveLocationToTable(naboo);
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, scn.GetDSCard("nute"));
        // Obsidian 7 alone at Naboo: Dark controls the system.
        if (complete)
            scn.MoveCardsToLocation(naboo, scn.GetDSCard("obsidian"));
    }

    @Test
    public void InCompleteControlCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("In Complete Control", row.name());
        assertEquals("Your Invasion flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void NeimoidianInTheThroneRoomAndNabooControlledFlipItAndEarnItForDarkOnly() {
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

    /** Nute Gunray controls the Throne Room, but Dark does not control the Naboo system. */
    @Test
    public void ThroneRoomWithoutTheNabooSystemDoesNotFlipIt() {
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
