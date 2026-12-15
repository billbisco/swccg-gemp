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
 * Sanity And Compassion (sanity-and-compassion), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your Plead My Case To The Senate flips."
 * <p>
 * Plead My Case To The Senate: "Flip this card if you have 3 senators (or 2 senators, at least one with a peace
 * agenda) at Galactic Senate." Liana Merian has a peace agenda (peace, trade); Yarua has none (justice, taxation).
 */
public class Achievement_sanity_and_compassion_Tests {
    private static final String ID = "sanity-and-compassion";

    /** Coruscant: Galactic Senate, Liana Merian and Yarua. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>() {{
                    put("senate", "12_75"); // Coruscant: Galactic Senate
                    put("liana", "12_11"); // Liana Merian
                    put("yarua", "12_34"); // Yarua
                }},
                new HashMap<>(),
                "12_88", // Plead My Case To The Senate / Sanity And Compassion
                null);
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetLSCard("objective"));
        var senate = scn.GetLSCard("senate");
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, scn.GetLSCard("liana"));
        if (complete)
            scn.MoveCardsToLocation(senate, scn.GetLSCard("yarua"));
    }

    @Test
    public void SanityAndCompassionCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Sanity And Compassion", row.name());
        assertEquals("Your Plead My Case To The Senate flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TwoSenatorsOneWithAPeaceAgendaFlipItAndEarnItForLightOnly() {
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

    /** Liana Merian (peace agenda) alone at the Galactic Senate: one senator short. */
    @Test
    public void ASinglePeaceSenatorDoesNotFlipIt() {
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
