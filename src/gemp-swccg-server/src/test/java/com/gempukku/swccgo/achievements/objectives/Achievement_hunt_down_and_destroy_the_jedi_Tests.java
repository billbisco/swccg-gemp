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
 * Hunt Down And Destroy The Jedi (hunt-down-and-destroy-the-jedi), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your Hunt Down And Destroy The Jedi flips."
 * <p>
 * Hunt Down And Destroy The Jedi: "Flip this card if Vader is at a battleground site and no Light Jedi or Luke is
 * at a battleground site." Tatooine: Marketplace and Cloud City: Chasm Walkway (the default starting sites) each have
 * one Light and one Dark icon, so both are battlegrounds.
 */
public class Achievement_hunt_down_and_destroy_the_jedi_Tests {
    private static final String ID = "hunt-down-and-destroy-the-jedi";

    /** Darth Vader for Dark; Luke Skywalker for Light. */
    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                null,
                "7_297"); // Hunt Down And Destroy The Jedi / Their Fire Has Gone Out Of The Universe
    }

    /** Puts the objective and the table in place. {@code complete} adds the last piece of the flip condition. */
    private void setUp(VirtualTableScenario scn, boolean complete) {
        placeObjective(scn, scn.GetDSCard("objective"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        // Luke at a battleground site stops the flip; without him the condition is met.
        if (!complete)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
    }

    @Test
    public void HuntDownAndDestroyTheJediCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hunt Down And Destroy The Jedi", row.name());
        assertEquals("Your Hunt Down And Destroy The Jedi flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void VaderAtABattlegroundWithNoLukeFlipsItAndEarnsItForDarkOnly() {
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

    /** Vader is at a battleground site, but so is Luke. */
    @Test
    public void LukeAtABattlegroundSiteStopsTheFlip() {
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
