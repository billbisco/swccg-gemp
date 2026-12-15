package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.achievements.objectives.ObjectiveTable.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The Ultimate Power In The Universe (the-ultimate-power-in-the-universe), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your Set Your Course For Alderaan flips."
 * <p>
 * Set Your Course For Alderaan: "Flip this card if Alderaan is 'blown away.'" Dark plays Commence Primary
 * Ignition (2_130) from hand with the Death Star orbiting Alderaan, the Superlaser aboard and two Death Star sites
 * on table: destiny + Y 2 - Z 0 must be more than 8. Destiny 7 makes 9 (Alderaan is blown away); destiny 6 makes 8
 * (the shot misses).
 */
public class Achievement_the_ultimate_power_in_the_universe_Tests {
    private static final String ID = "the-ultimate-power-in-the-universe";

    private VirtualTableScenario GetScenario() {
        return scenario(
                new HashMap<>() {{
                    put("alderaan", "1_121"); // Alderaan
                }},
                new HashMap<>() {{
                    put("ignition", "2_130"); // Commence Primary Ignition
                    put("deathStar", "2_143"); // Death Star
                    put("laser", "2_161"); // Superlaser
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                    put("bay", "1_285"); // Death Star: Docking Bay 327
                }},
                null,
                "111_6"); // Set Your Course For Alderaan / The Ultimate Power In The Universe
    }

    /** The objective on table, the Death Star armed over Alderaan, ignition in hand, Dark's control phase. */
    private void armOverAlderaan(VirtualTableScenario scn) {
        placeObjective(scn, scn.GetDSCard("objective"));
        var deathStar = scn.GetDSCard("deathStar");
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(scn.GetLSCard("alderaan"));
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.AttachCardsTo(deathStar, scn.GetDSCard("laser"));
        deathStar.setSystemOrbited(Title.Alderaan);
        scn.MoveCardsToDSHand(scn.GetDSCard("ignition"));
        scn.SkipToDSTurn(Phase.CONTROL);
    }

    @Test
    public void TheUltimatePowerInTheUniverseCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Ultimate Power In The Universe", row.name());
        assertEquals("Your Set Your Course For Alderaan flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void BlowingAwayAlderaanFlipsItAndEarnsItForDarkOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        armOverAlderaan(scn);
        var objective = scn.GetDSCard("objective");
        assertNotFlipped(objective);

        // Destiny 7 + Y 2 - Z 0 = 9 > 8: a hit, and Alderaan is blown away.
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(scn.GetDSCard("ignition"));
        scn.PassAllResponses();

        assertTrue(scn.GetLSCard("alderaan").isBlownAway());
        assertFlipped(objective);
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AShotThatMissesAlderaanDoesNotFlipIt() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        armOverAlderaan(scn);
        var objective = scn.GetDSCard("objective");

        // Destiny 6 + Y 2 - Z 0 = 8, not more than 8: the shot misses.
        scn.PrepareDSDestiny(6);
        scn.DSPlayCard(scn.GetDSCard("ignition"));
        scn.PassAllResponses();

        assertFalse(scn.GetLSCard("alderaan").isBlownAway());
        assertNotFlipped(objective);
        awards.AssertNobodyEarned(ID);
    }
}
