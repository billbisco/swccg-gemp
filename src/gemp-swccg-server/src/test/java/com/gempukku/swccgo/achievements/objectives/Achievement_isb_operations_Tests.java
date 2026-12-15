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
 * ISB Operations (isb-operations), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your ISB Operations flips."
 * <p>
 * ISB Operations: "Flip this card if ISB agents control at least two Rebel Base locations or if four ISB agents
 * are on table." While it is on table, your characters with 'ISB', 'Rebel' or 'Rebellion' in lore are ISB agents:
 * Fivedesix, Colonel Wullf Yularen, Lt. Pol Treidum and Officer Evax all qualify.
 */
public class Achievement_isb_operations_Tests {
    private static final String ID = "isb-operations";

    /** Four Dark characters whose lore names ISB or the Rebels. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("fivedesix", "1_163"); // 5D6-RA-7 (Fivedesix)
                    put("yularen", "1_166"); // Colonel Wullf Yularen
                    put("treidum", "2_95"); // Lt. Pol Treidum
                    put("evax", "2_98"); // Officer Evax
                }},
                null,
                "7_299"); // ISB Operations / Empire's Sinister Agents
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetDSCard("objective"));
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("fivedesix"), scn.GetDSCard("yularen"), scn.GetDSCard("treidum"));
        if (complete)
            scn.MoveCardsToLocation(site, scn.GetDSCard("evax"));
    }

    @Test
    public void ISBOperationsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("ISB Operations", row.name());
        assertEquals("Your ISB Operations flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void FourISBAgentsOnTableFlipItAndEarnItForDarkOnly() {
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

    /** Three ISB agents on table, one short of four. */
    @Test
    public void ThreeISBAgentsDoNotFlipIt() {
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
