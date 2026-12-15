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
 * This Deal Is Getting Worse All The Time (this-deal-is-getting-worse-all-the-time-ds), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your This Deal Is Getting Worse All The Time flips."
 * <p>
 * This Deal Is Getting Worse All The Time: "Flip this card if Dark Deal on table and you occupy Bespin System and
 * Bespin: Cloud City." Obsidian 7 and Obsidian 8 (permanent pilots) give Dark presence at both.
 */
public class Achievement_this_deal_is_getting_worse_all_the_time_ds_Tests {
    private static final String ID = "this-deal-is-getting-worse-all-the-time-ds";

    /** Bespin, Bespin: Cloud City, Dark Deal, Obsidian 7 and Obsidian 8. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("bespin", "5_164"); // Bespin
                    put("cloudcity", "5_165"); // Bespin: Cloud City
                    put("deal", "5_115"); // Dark Deal
                    put("obsidian7", "5_175"); // Obsidian 7
                    put("obsidian8", "5_176"); // Obsidian 8
                }},
                null,
                "109_12"); // This Deal Is Getting Worse All The Time / Pray I Don't Alter It Any Further
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetDSCard("objective"));
        var bespin = scn.GetDSCard("bespin");
        var cloudCity = scn.GetDSCard("cloudcity");
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToLocation(bespin, scn.GetDSCard("obsidian7"));
        scn.MoveCardsToLocation(cloudCity, scn.GetDSCard("obsidian8"));
        if (complete)
            scn.AttachCardsTo(cloudCity, scn.GetDSCard("deal"));
    }

    @Test
    public void ThisDealIsGettingWorseAllTheTimeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("This Deal Is Getting Worse All The Time", row.name());
        assertEquals("Your This Deal Is Getting Worse All The Time flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DarkDealWithBespinAndCloudCityOccupiedFlipsItAndEarnsItForDarkOnly() {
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

    /** Dark occupies Bespin and Bespin: Cloud City, but Dark Deal is not on table. */
    @Test
    public void OccupyingBothWithoutDarkDealDoesNotFlipIt() {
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
