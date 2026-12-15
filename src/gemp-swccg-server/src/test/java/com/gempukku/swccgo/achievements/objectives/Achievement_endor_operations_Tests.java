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
 * Endor Operations (endor-operations), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your Endor Operations flips."
 * <p>
 * Endor Operations: "Flip this card if Ominous Rumors and Establish Secret Base are both on table." Both Effects
 * deploy on the Endor system. The check runs whenever the table changes.
 */
public class Achievement_endor_operations_Tests {
    private static final String ID = "endor-operations";

    /** Endor system, Ominous Rumors and Establish Secret Base. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("endor", "8_157");
                    put("rumors", "8_127"); // Ominous Rumors
                    put("secret", "8_124"); // Establish Secret Base
                }},
                null,
                "8_167"); // Endor Operations / Imperial Outpost
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetDSCard("objective"));
        var endor = scn.GetDSCard("endor");
        scn.MoveLocationToTable(endor);
        scn.AttachCardsTo(endor, scn.GetDSCard("rumors"));
        if (complete)
            scn.AttachCardsTo(endor, scn.GetDSCard("secret"));
    }

    @Test
    public void EndorOperationsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Endor Operations", row.name());
        assertEquals("Your Endor Operations flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void OminousRumorsAndEstablishSecretBaseOnTableFlipItAndEarnItForDarkOnly() {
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

    /** Ominous Rumors is on table, Establish Secret Base is not. */
    @Test
    public void OminousRumorsAloneDoesNotFlipIt() {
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
