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
 * One In A Million (one-in-a-million), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your Massassi Base Operations flips."
 * <p>
 * Massassi Base Operations: "Flip this card if you control three Yavin 4 sites and opponent controls fewer than
 * three Yavin 4 sites." The check runs whenever the table changes.
 */
public class Achievement_one_in_a_million_Tests {
    private static final String ID = "one-in-a-million";

    /** Yavin 4 system with its Docking Bay, Jungle and Massassi Throne Room. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>() {{
                    put("yavin", "1_135");
                    put("bay", "1_136");
                    put("jungle", "1_137");
                    put("throne", "1_138");
                }},
                new HashMap<>(),
                "111_4", // Massassi Base Operations / One In A Million
                null);
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetLSCard("objective"));
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        // A Rebel Trooper alone at each site: Light controls it.
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSCard("jungle"), scn.GetLSFiller(2));
        if (complete)
            scn.MoveCardsToLocation(scn.GetLSCard("throne"), scn.GetLSFiller(3));
    }

    @Test
    public void OneInAMillionCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("One In A Million", row.name());
        assertEquals("Your Massassi Base Operations flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ControllingThreeYavin4SitesFlipsItAndEarnsItForLightOnly() {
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

    /** Light controls two Yavin 4 sites, one short of three. */
    @Test
    public void ControllingOnlyTwoYavin4SitesDoesNotFlipIt() {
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
