package com.gempukku.swccgo.achievements.objectives;

import com.gempukku.swccgo.achievements.AchievementCatalog;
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
 * I Can Save Him (i-can-save-him), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your There Is Good In Him flips."
 * <p>
 * There Is Good In Him is deployed by its own startup text (Chief Chirpa's Hut with Luke Skywalker, Jedi Knight and
 * Luke's Lightsaber, Endor: Landing Platform, I Feel The Conflict). Its text: "When any Imperial is at Luke's site,
 * Luke is captured ... Flip this card if Luke captured."
 */
public class Achievement_i_can_save_him_Tests {
    private static final String ID = "i-can-save-him";

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>(),
                20,
                20,
                StartingSetup.ThereIsGoodInHimObjective,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ICanSaveHimCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Can Save Him", row.name());
        assertEquals("Your There Is Good In Him flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void AnImperialAtLukesSiteCapturesLukeFlipsItAndEarnsItForLightOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = scn.GetLSCard("tigih");
        var luke = scn.GetLSCard("lsjk");
        assertNotFlipped(objective);

        // A Stormtrooper (Imperial) at Chief Chirpa's Hut, Luke's site.
        scn.MoveCardsToLocation(scn.GetLSCard("hut"), scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.CONTROL);

        assertTrue(luke.isCaptive());
        assertFlipped(objective);
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** The Stormtrooper is at the Landing Platform, not at Luke's site: Luke is not captured. */
    @Test
    public void AnImperialAtTheLandingPlatformDoesNotFlipIt() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = scn.GetLSCard("tigih");
        var luke = scn.GetLSCard("lsjk");

        scn.MoveCardsToLocation(scn.GetLSCard("platform"), scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.CONTROL);

        assertFalse(luke.isCaptive());
        assertNotFlipped(objective);
        awards.AssertNobodyEarned(ID);
    }
}
