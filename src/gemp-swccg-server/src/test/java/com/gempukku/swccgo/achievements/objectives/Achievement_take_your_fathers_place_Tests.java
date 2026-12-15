package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.achievements.objectives.ObjectiveTable.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Take Your Father's Place (take-your-fathers-place), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your Bring Him Before Me flips."
 * <p>
 * Bring Him Before Me is deployed by its own startup text (Throne Room, Insignificant Rebellion, Your Destiny).
 * Its text: "If Luke is present with Vader and Vader is not escorting a captive, Luke is captured and seized by
 * Vader ... Flip this card if Luke captured."
 */
public class Achievement_take_your_fathers_place_Tests {
    private static final String ID = "take-your-fathers-place";

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.BHBMObjective,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TakeYourFathersPlaceCatalogRowIsCorrect() {
        assertCatalogRow(ID, "Take Your Father's Place", "Your Bring Him Before Me flips.", 5, "Dark Side");
    }

    @Test
    public void LukePresentWithVaderIsCapturedFlipsItAndEarnsItForDarkOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = scn.GetDSCard("bhbm");
        var throne = scn.GetDSCard("throne");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        assertNotFlipped(objective);

        scn.MoveCardsToLocation(throne, vader, luke);
        scn.SkipToPhase(Phase.CONTROL);

        assertTrue(luke.isCaptive());
        assertEquals(vader, luke.getEscort());
        assertFlipped(objective);
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** Luke is in the Throne Room with a Stormtrooper, not Vader: he is not captured. */
    @Test
    public void LukeWithoutVaderIsNotCapturedAndItDoesNotFlip() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = scn.GetDSCard("bhbm");
        var throne = scn.GetDSCard("throne");
        var luke = scn.GetLSCard("luke");

        scn.MoveCardsToLocation(throne, scn.GetDSFiller(1), luke);
        scn.SkipToPhase(Phase.CONTROL);

        assertFalse(luke.isCaptive());
        assertNotFlipped(objective);
        awards.AssertNobodyEarned(ID);
    }
}
