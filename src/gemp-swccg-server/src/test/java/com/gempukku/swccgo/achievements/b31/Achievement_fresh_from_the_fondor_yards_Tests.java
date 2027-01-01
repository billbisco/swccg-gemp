package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Fresh From The Fondor Yards (fresh-from-the-fondor-yards), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You deploy Executor to Fondor."
 * <p>
 * Fondor (Special Edition, Dark Side text): "Executor deploys -5 here." Dark deploys Executor (Dagobah, deploy 15) to
 * Fondor for 10 Force. Near misses: a Victory-Class Star Destroyer deployed to Fondor, and Executor deployed to Kessel.
 */
public class Achievement_fresh_from_the_fondor_yards_Tests {
    private static final String ID = "fresh-from-the-fondor-yards";

    private static VirtualTableScenario table() {
        return B31Table.open(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("fondor", "7_283");      // Fondor
                    put("kessel", "1_288");      // Kessel
                    put("executor", "4_167");    // Executor
                    put("vsd", "2_155");         // Victory-Class Star Destroyer
                }}, 40);
    }

    private static void darkDeploys(VirtualTableScenario scn, String starship, String system, int force) {
        scn.MoveLocationToTable(scn.GetDSCard(system));
        scn.MoveCardsToHand(scn.GetDSCard(starship));
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
        int forcePile = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(starship));
        scn.DSChooseCard(scn.GetDSCard(system));
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard(system), scn.GetDSCard(starship).getAtLocation());
        assertEquals(force, forcePile - scn.GetDSForcePileCount());
    }

    @Test
    public void FreshFromTheFondorYardsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fresh From The Fondor Yards", row.name());
        assertEquals("You deploy Executor to Fondor.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ExecutorDeployedToFondorEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Executor deploys 15 - 5 = 10 at Fondor.
        darkDeploys(scn, "executor", "fondor", 10);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Fondor", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AVictoryClassStarDestroyerDeployedToFondorEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // The Victory-Class Star Destroyer deploys for 6.
        darkDeploys(scn, "vsd", "fondor", 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ExecutorDeployedToKesselEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Kessel: "Your starships deploy -1 here": 15 - 1 = 14.
        darkDeploys(scn, "executor", "kessel", 14);

        awards.AssertNobodyEarned(ID);
    }
}
