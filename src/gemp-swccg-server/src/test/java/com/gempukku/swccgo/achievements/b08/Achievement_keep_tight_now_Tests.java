package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Keep Tight Now (keep-tight-now), Ships and places, 3 points, Light Side.
 * Catalog wording: "You have 4 or more T-47s on table at once."
 * <p>
 * Rogue 1 (3_66), Rogue 2 (3_67) and Snowspeeder (3_69) are T-47s. Light deploys a second Snowspeeder (permanent
 * pilot, 2 Force) to Hoth: North Ridge (4th Marker) (3_62).
 */
public class Achievement_keep_tight_now_Tests {
    private static final String ID = "keep-tight-now";

    @Test
    public void KeepTightNowCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Keep Tight Now", row.name());
        assertEquals("You have 4 or more T-47s on table at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TheFourthT47EarnsItForLightOnly() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, scn.GetLSCard("rogue1"), scn.GetLSCard("rogue2"), scn.GetLSCard("snowspeeder1"));
        var awards = AchievementRecorder.attach(scn);

        lightDeploysTheSecondSnowspeeder(scn);

        assertEquals(4, t47s(scn));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThreeT47sEarnNothing() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, scn.GetLSCard("rogue1"), scn.GetLSCard("rogue2"));
        var awards = AchievementRecorder.attach(scn);

        lightDeploysTheSecondSnowspeeder(scn);

        assertEquals(3, t47s(scn));
        awards.AssertNobodyEarned(ID);
    }

    private static void lightDeploysTheSecondSnowspeeder(VirtualTableScenario scn) {
        var snowspeeder = scn.GetLSCard("snowspeeder2");
        scn.MoveCardsToLSHand(snowspeeder);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(snowspeeder);
        scn.LSChooseCard(scn.GetLSCard("ridge"));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("ridge"), snowspeeder.getAtLocation());
    }

    private static int t47s(VirtualTableScenario scn) {
        return Filters.filterActive(scn.game(), null, Filters.and(Filters.owner(scn.LS), Filters.T_47)).size();
    }

    private static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>() {{
                    put("ridge", "3_62");
                    put("rogue1", "3_66");
                    put("rogue2", "3_67");
                    put("snowspeeder1", "3_69");
                    put("snowspeeder2", "3_69");
                }},
                new HashMap<>());
    }
}
