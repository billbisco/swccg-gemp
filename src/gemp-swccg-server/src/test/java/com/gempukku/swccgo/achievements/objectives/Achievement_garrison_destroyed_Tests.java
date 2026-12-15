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
 * Garrison Destroyed (garrison-destroyed), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your Rebel Strike Team flips."
 * <p>
 * Rebel Strike Team: "Flip this card if Bunker 'blown away' or if, during your move phase, you control three
 * exterior Endor sites (with two Rebel scouts at each)." The check runs whenever the table changes during Light's
 * move phase, so the start of that phase is enough. Endor Scout Troopers are Rebel scouts.
 */
public class Achievement_garrison_destroyed_Tests {
    private static final String ID = "garrison-destroyed";

    /** Three exterior Endor sites (Back Door, Dense Forest, Great Forest) and six Endor Scout Troopers. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>() {{
                    put("door", "8_69"); // Endor: Back Door
                    put("dense", "8_72"); // Endor: Dense Forest
                    put("great", "8_74"); // Endor: Great Forest
                    put("scout1", "8_10"); // Endor Scout Trooper
                    put("scout2", "8_10");
                    put("scout3", "8_10");
                    put("scout4", "8_10");
                    put("scout5", "8_10");
                    put("scout6", "8_10");
                }},
                new HashMap<>(),
                "8_78", // Rebel Strike Team / Garrison Destroyed
                null);
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetLSCard("objective"));
        scn.MoveLocationToTable(scn.GetLSCard("door"));
        scn.MoveLocationToTable(scn.GetLSCard("dense"));
        scn.MoveLocationToTable(scn.GetLSCard("great"));
        scn.MoveCardsToLocation(scn.GetLSCard("door"), scn.GetLSCard("scout1"), scn.GetLSCard("scout2"));
        scn.MoveCardsToLocation(scn.GetLSCard("dense"), scn.GetLSCard("scout3"), scn.GetLSCard("scout4"));
        scn.MoveCardsToLocation(scn.GetLSCard("great"), scn.GetLSCard("scout5"));
        if (complete)
            scn.MoveCardsToLocation(scn.GetLSCard("great"), scn.GetLSCard("scout6"));
    }

    @Test
    public void GarrisonDestroyedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Garrison Destroyed", row.name());
        assertEquals("Your Rebel Strike Team flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TwoScoutsAtEachOfThreeExteriorEndorSitesFlipItInLightsMovePhase() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, true);
        var objective = scn.GetLSCard("objective");
        assertNotFlipped(objective);

        // Light's move phase starts: a table change during Light's move phase.
        scn.SkipToLSTurn(Phase.MOVE);

        assertFlipped(objective);
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** Two scouts at two exterior Endor sites, only one at the third. */
    @Test
    public void OneScoutShortAtTheThirdSiteDoesNotFlipIt() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        setUp(scn, false);
        var objective = scn.GetLSCard("objective");

        scn.SkipToLSTurn(Phase.MOVE);

        assertNotFlipped(objective);
        awards.AssertNobodyEarned(ID);
    }
}
