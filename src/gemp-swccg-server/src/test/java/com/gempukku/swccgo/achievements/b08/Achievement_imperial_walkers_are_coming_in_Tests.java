package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Imperial Walkers Are Coming In (imperial-walkers-are-coming-in), Ships and places, 1 point, Dark Side.
 * Catalog wording: "You deploy an AT-AT to a Hoth site."
 * <p>
 * Blizzard Walker (3_157) is an AT-AT; Blizzard Scout 1 (3_156) is an AT-ST. Hoth: North Ridge (4th Marker) (3_149)
 * is a Hoth site with a Dark Side icon; Tatooine: Marketplace (Dark's starting site) is not on Hoth.
 */
public class Achievement_imperial_walkers_are_coming_in_Tests {
    private static final String ID = "imperial-walkers-are-coming-in";

    @Test
    public void ImperialWalkersAreComingInCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Imperial Walkers Are Coming In", row.name());
        assertEquals("You deploy an AT-AT to a Hoth site.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DeployingBlizzardWalkerToNorthRidgeEarnsItForDarkOnly() {
        var scn = scenario();
        var ridge = scn.GetDSCard("ridge");
        var walker = scn.GetDSCard("walker");
        scn.StartGame();
        scn.MoveLocationToTable(ridge);
        var awards = AchievementRecorder.attach(scn);

        darkDeploys(scn, walker, ridge, 6);

        assertEquals(ridge, walker.getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingBlizzardWalkerToTatooineEarnsNothing() {
        var scn = scenario();
        var walker = scn.GetDSCard("walker");
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        var awards = AchievementRecorder.attach(scn);

        darkDeploys(scn, walker, marketplace, 6);

        assertEquals(marketplace, walker.getAtLocation());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DeployingAnATSTToNorthRidgeEarnsNothing() {
        var scn = scenario();
        var ridge = scn.GetDSCard("ridge");
        var scout = scn.GetDSCard("scout");
        scn.StartGame();
        scn.MoveLocationToTable(ridge);
        var awards = AchievementRecorder.attach(scn);

        darkDeploys(scn, scout, ridge, 3);

        assertEquals(ridge, scout.getAtLocation());
        awards.AssertNobodyEarned(ID);
    }

    /** Dark deploys {@code card} from hand to {@code where} in its deploy phase. */
    private static void darkDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where, int force) {
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.DSChooseCard(where);
        scn.PassAllResponses();
    }

    private static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>(),
                new HashMap<>() {{
                    put("ridge", "3_149");
                    put("walker", "3_157");
                    put("scout", "3_156");
                }});
    }
}
