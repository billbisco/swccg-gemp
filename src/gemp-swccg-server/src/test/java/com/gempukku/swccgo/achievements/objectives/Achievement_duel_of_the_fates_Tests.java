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
 * Duel Of The Fates (duel-of-the-fates), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your We'll Handle This flips."
 * <p>
 * We'll Handle This: "Flip this card if an opponent's Dark Jedi is present at an interior Naboo battleground
 * site." Theed Palace Generator Core is interior with Light and Dark icons; Theed Palace Courtyard is exterior.
 */
public class Achievement_duel_of_the_fates_Tests {
    private static final String ID = "duel-of-the-fates";

    /** Naboo: Theed Palace Generator Core and Theed Palace Courtyard; Darth Maul for Dark. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>() {{
                    put("core", "13_32"); // Naboo: Theed Palace Generator Core
                    put("courtyard", "12_81"); // Naboo: Theed Palace Courtyard
                }},
                new HashMap<>() {{
                    put("maul", "11_54"); // Darth Maul
                }},
                "13_46", // We'll Handle This / Duel Of The Fates
                null);
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetLSCard("objective"));
        scn.MoveLocationToTable(scn.GetLSCard("core"));
        scn.MoveLocationToTable(scn.GetLSCard("courtyard"));
        // Interior battleground site for the flip; the exterior Courtyard for the near miss.
        scn.MoveCardsToLocation(scn.GetLSCard(complete ? "core" : "courtyard"), scn.GetDSCard("maul"));
    }

    @Test
    public void DuelOfTheFatesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Duel Of The Fates", row.name());
        assertEquals("Your We'll Handle This flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void MaulPresentAtTheGeneratorCoreFlipsItAndEarnsItForLightOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, true);
        var objective = scn.GetLSCard("objective");
        assertNotFlipped(objective);

        // The next phase change is a table change, so the objective checks its flip condition.
        scn.SkipToPhase(Phase.CONTROL);

        assertFlipped(objective);
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** Maul is at a Naboo battleground site, but an exterior one. */
    @Test
    public void MaulAtTheExteriorCourtyardDoesNotFlipIt() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, false);
        var objective = scn.GetLSCard("objective");

        scn.SkipToPhase(Phase.CONTROL);

        assertNotFlipped(objective);
        awards.AssertNobodyEarned(ID);
    }
}
