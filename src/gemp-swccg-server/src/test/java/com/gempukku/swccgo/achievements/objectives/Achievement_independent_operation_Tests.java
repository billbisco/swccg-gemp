package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.achievements.objectives.ObjectiveTable.*;

/**
 * Independent Operation (independent-operation), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your Quiet Mining Colony flips."
 * <p>
 * Quiet Mining Colony: "Flip this card if opponent controls no Bespin locations and you control Bespin: Cloud City
 * and at least two Cloud City sites (one if Lando or Lobot on Cloud City)." An X-wing (permanent pilot) gives Light
 * presence at the Bespin: Cloud City sector. Cloud City: Chasm Walkway is the default Light starting site.
 */
public class Achievement_independent_operation_Tests {
    private static final String ID = "independent-operation";

    /** Bespin: Cloud City, Cloud City: Guest Quarters and an X-wing. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>() {{
                    put("cloudcity", "5_77"); // Bespin: Cloud City
                    put("quarters", "5_80"); // Cloud City: Guest Quarters
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>(),
                "109_4", // Quiet Mining Colony / Independent Operation
                null);
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetLSCard("objective"));
        var cloudCity = scn.GetLSCard("cloudcity");
        var quarters = scn.GetLSCard("quarters");
        scn.MoveLocationToTable(cloudCity);
        scn.MoveLocationToTable(quarters);
        scn.MoveCardsToLocation(cloudCity, scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(1));
        if (complete)
            scn.MoveCardsToLocation(quarters, scn.GetLSFiller(2));
    }

    @Test
    public void IndependentOperationCatalogRowIsCorrect() {
        assertCatalogRow(ID, "Independent Operation", "Your Quiet Mining Colony flips.", 5, "Light Side");
    }

    @Test
    public void ControllingCloudCityAndTwoCloudCitySitesFlipsItAndEarnsItForLightOnly() {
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

    /** Light controls Bespin: Cloud City and Chasm Walkway, but Guest Quarters is empty (no Lando or Lobot). */
    @Test
    public void ControllingOnlyOneCloudCitySiteDoesNotFlipIt() {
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
