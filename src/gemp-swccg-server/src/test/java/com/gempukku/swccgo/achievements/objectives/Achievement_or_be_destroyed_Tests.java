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
 * Or Be Destroyed (or-be-destroyed), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your You Can Either Profit By This flips."
 * <p>
 * You Can Either Profit By This... is deployed by its own startup text (Tatooine: Jabba's Palace and Audience
 * Chamber, with Han frozen there). Its text: "Flip this card if Han is on Tatooine and not a captive." The card's
 * title ends in "..."; the achievement matches either spelling.
 */
public class Achievement_or_be_destroyed_Tests {
    private static final String ID = "or-be-destroyed";

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>(),
                20,
                20,
                StartingSetup.ProfitObjective,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void OrBeDestroyedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Or Be Destroyed", row.name());
        assertEquals("Your You Can Either Profit By This flips.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ReleasingHanOnTatooineFlipsItAndEarnsItForLightOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = scn.GetLSCard("profit");
        var han = scn.GetLSCard("han");
        // A Rebel Trooper with frozen Han in the Audience Chamber, no Dark card there.
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), scn.GetLSFiller(1));

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(han.isCaptive());
        assertNotFlipped(objective);
        scn.LSChooseAction("Release an unattended frozen captive");
        scn.LSChooseCard(han);

        assertFalse(han.isCaptive());
        assertFlipped(objective);
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** Han is on Tatooine but still a frozen captive: no flip through a whole turn. */
    @Test
    public void HanStillACaptiveDoesNotFlipIt() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = scn.GetLSCard("profit");
        var han = scn.GetLSCard("han");
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), scn.GetLSFiller(1));

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.SkipToPhase(Phase.BATTLE);

        assertTrue(han.isCaptive());
        assertNotFlipped(objective);
        awards.AssertNobodyEarned(ID);
    }
}
