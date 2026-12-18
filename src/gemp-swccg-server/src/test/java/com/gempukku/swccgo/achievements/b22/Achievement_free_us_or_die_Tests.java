package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Free Us Or Die (free-us-or-die), Objectives group, 5 points, Light Side.
 * Catalog wording: "Your Or Be Destroyed retrieves 10 Force."
 * <p>
 * You Can Either Profit By This... is deployed by its own startup text (Tatooine: Jabba's Palace and Audience
 * Chamber, with Han Solo frozen there). With a Rebel Trooper in the Audience Chamber, Light releases Han in its deploy
 * phase ("Release an unattended frozen captive"); the objective flips to Or Be Destroyed: "Immediately retrieve 5
 * Force (or 10 if Han has power &lt; 4) once per game." Han Solo (Premiere) is power 3, so it retrieves 10, as far as
 * the Lost Pile allows.
 */
public class Achievement_free_us_or_die_Tests {
    private static final String ID = "free-us-or-die";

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

    /** Light's Lost Pile holds {@code lost} Rebel Troopers; Light releases Han and the objective flips and retrieves. */
    private void releaseHan(VirtualTableScenario scn, int lost) {
        var han = scn.GetLSCard("han");
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), scn.GetLSFiller(1));
        for (int i = 0; i < lost; i++)
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(2 + i));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(han.isCaptive());
        assertEquals(lost, scn.GetLSLostPileCount());

        scn.LSChooseAction("Release an unattended frozen captive");
        scn.LSChooseCard(han);
        // The retrieval opens a response window for each card retrieved.
        scn.PassAllResponses();

        assertFalse(han.isCaptive());
        assertEquals(3, scn.GetPower(han));
        assertTrue(scn.GetLSCard("profit").isFlipped());
    }

    @Test
    public void FreeUsOrDieCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Free Us Or Die", row.name());
        assertEquals("Your Or Be Destroyed retrieves 10 Force.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Han is power 3, and 10 cards are in the Lost Pile: all 10 are retrieved. */
    @Test
    public void OrBeDestroyedRetrievingTenForceEarnsItForLightOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        releaseHan(scn, 10);

        assertEquals(0, scn.GetLSLostPileCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** The same flip with only 9 cards in the Lost Pile: 9 Force retrieved, one short. */
    @Test
    public void RetrievingNineForceDoesNotEarnIt() {
        var scn = GetScenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        releaseHan(scn, 9);

        assertEquals(0, scn.GetLSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
