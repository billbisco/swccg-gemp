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
 * Ralltiir Operations (ralltiir-operations), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your Ralltiir Operations flips."
 * <p>
 * Ralltiir Operations: "Flip this card if Imperials control at least three Ralltiir sites and opponent controls
 * no Ralltiir locations." The check runs whenever the table changes, so the start of the next phase is enough once
 * the Imperials are in place.
 */
public class Achievement_ralltiir_operations_Tests {
    private static final String ID = "ralltiir-operations";

    /** Ralltiir system and three Dark ◇ sites placed on Ralltiir: Desert, Forest and Jungle. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("ralltiir", "2_148");
                    put("desert", "7_281");
                    put("forest", "7_284");
                    put("jungle", "7_285");
                }},
                null,
                "7_300"); // Ralltiir Operations / In The Hands Of The Empire
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetDSCard("objective"));
        scn.MoveLocationToTable(scn.GetDSCard("ralltiir"));
        placeSite(scn, scn.GetDSCard("desert"), "Ralltiir");
        placeSite(scn, scn.GetDSCard("forest"), "Ralltiir");
        placeSite(scn, scn.GetDSCard("jungle"), "Ralltiir");
        // A Stormtrooper (Imperial) alone at each site: the Imperials control it.
        scn.MoveCardsToLocation(scn.GetDSCard("desert"), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetDSFiller(2));
        if (complete)
            scn.MoveCardsToLocation(scn.GetDSCard("jungle"), scn.GetDSFiller(3));
    }

    @Test
    public void RalltiirOperationsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Ralltiir Operations", row.name());
        assertEquals("Your Ralltiir Operations flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ImperialsControllingThreeRalltiirSitesFlipItAndEarnItForDarkOnly() {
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

    /** Two Imperial-controlled Ralltiir sites, one short of three. */
    @Test
    public void ImperialsControllingOnlyTwoRalltiirSitesDoNotFlipIt() {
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
