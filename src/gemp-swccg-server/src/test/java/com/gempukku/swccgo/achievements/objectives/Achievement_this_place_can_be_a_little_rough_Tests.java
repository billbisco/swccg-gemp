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
 * This Place Can Be A Little Rough (this-place-can-be-a-little-rough), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your Watch Your Step flips."
 * <p>
 * Watch Your Step: "Flip this card if you occupy two battlegrounds with smugglers or have completed two Kessel
 * Runs." Tatooine: Marketplace and Cloud City: Chasm Walkway (the default starting sites) are both battlegrounds.
 */
public class Achievement_this_place_can_be_a_little_rough_Tests {
    private static final String ID = "this-place-can-be-a-little-rough";

    /** Han Solo and a Corellian, both smugglers. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("corellian", "2_6"); // Corellian
                }},
                new HashMap<>(),
                "10_26", // Watch Your Step / This Place Can Be A Little Rough
                null);
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetLSCard("objective"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        if (complete)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("corellian"));
    }

    @Test
    public void ThisPlaceCanBeALittleRoughCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("This Place Can Be A Little Rough", row.name());
        assertEquals("Your Watch Your Step flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SmugglersOccupyingTwoBattlegroundsFlipItAndEarnItForLightOnly() {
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

    /** Han occupies one battleground; no smuggler at a second. */
    @Test
    public void ASmugglerAtOneBattlegroundDoesNotFlipIt() {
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
