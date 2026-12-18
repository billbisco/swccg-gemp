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
 * Walker Garrison (walker-garrison), Ships and places, 5 points, Dark Side.
 * Catalog wording: "You have AT-ATs at 3 different Hoth sites at the same time."
 * <p>
 * Blizzard 2 (3_155) waits at Hoth: Defensive Perimeter (3rd Marker), Blizzard 1 (3_154) at Hoth: Ice Plains
 * (5th Marker). Dark then deploys Blizzard Walker (3_157): to Hoth: North Ridge (4th Marker) that is a third Hoth
 * site; to the Ice Plains it is still two.
 */
public class Achievement_walker_garrison_Tests {
    private static final String ID = "walker-garrison";

    @Test
    public void WalkerGarrisonCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Walker Garrison", row.name());
        assertEquals("You have AT-ATs at 3 different Hoth sites at the same time.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThirdHothSiteWithAnATATEarnsItForDarkOnly() {
        var scn = scenario();
        var awards = setUp(scn);

        darkDeploysWalkerTo(scn, scn.GetDSCard("ridge"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SecondATATAtAnOccupiedSiteEarnsNothing() {
        var scn = scenario();
        var awards = setUp(scn);

        // Blizzard Walker joins Blizzard 1 at the Ice Plains: 3 AT-ATs, 2 Hoth sites.
        darkDeploysWalkerTo(scn, scn.GetDSCard("plains"));

        awards.AssertNobodyEarned(ID);
    }

    private static AchievementRecorder setUp(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("blizzard2"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("blizzard1"));
        return AchievementRecorder.attach(scn);
    }

    private static void darkDeploysWalkerTo(VirtualTableScenario scn, PhysicalCardImpl site) {
        var walker = scn.GetDSCard("walker");
        scn.MoveCardsToDSHand(walker);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(walker);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertEquals(site, walker.getAtLocation());
    }

    private static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>(),
                new HashMap<>() {{
                    put("perimeter", "3_144");
                    put("ridge", "3_149");
                    put("plains", "3_148");
                    put("blizzard1", "3_154");
                    put("blizzard2", "3_155");
                    put("walker", "3_157");
                }});
    }
}
