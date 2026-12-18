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
 * Biker Scout Patrol (biker-scout-patrol), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You have 4 or more speeder bikes piloted by biker scouts on table at once."
 * <p>
 * Four Speeder Bikes (8_169) at Endor: Great Forest (8_165); three are piloted by Biker Scout Troopers (8_92).
 * Dark then deploys a fourth pilot aboard the fourth bike: a Biker Scout Trooper, or (near miss) an Imperial Pilot
 * (1_180), who is no biker scout.
 */
public class Achievement_biker_scout_patrol_Tests {
    private static final String ID = "biker-scout-patrol";

    @Test
    public void BikerScoutPatrolCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Biker Scout Patrol", row.name());
        assertEquals("You have 4 or more speeder bikes piloted by biker scouts on table at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TheFourthBikerScoutAboardEarnsItForDarkOnly() {
        var scn = scenario();
        var awards = setUp(scn);

        darkDeploysAboardTheFourthBike(scn, scn.GetDSCard("biker4"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AnImperialPilotOnTheFourthBikeEarnsNothing() {
        var scn = scenario();
        var awards = setUp(scn);

        darkDeploysAboardTheFourthBike(scn, scn.GetDSCard("imperial"));

        awards.AssertNobodyEarned(ID);
    }

    private static AchievementRecorder setUp(VirtualTableScenario scn) {
        scn.StartGame();
        var forest = scn.GetDSCard("forest");
        scn.MoveLocationToTable(forest);
        for (int i = 1; i <= 4; i++)
            scn.MoveCardsToLocation(forest, scn.GetDSCard("bike" + i));
        for (int i = 1; i <= 3; i++)
            scn.BoardAsPilot(scn.GetDSCard("bike" + i), scn.GetDSCard("biker" + i));
        return AchievementRecorder.attach(scn);
    }

    private static void darkDeploysAboardTheFourthBike(VirtualTableScenario scn, PhysicalCardImpl pilot) {
        var bike = scn.GetDSCard("bike4");
        scn.MoveCardsToDSHand(pilot);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(pilot);
        scn.DSChooseCard(bike);
        scn.DSExpectDecision("capacity slot");
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertEquals(bike, pilot.getAttachedTo());
    }

    private static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>(),
                new HashMap<>() {{
                    put("forest", "8_165");
                    put("bike1", "8_169");
                    put("bike2", "8_169");
                    put("bike3", "8_169");
                    put("bike4", "8_169");
                    put("biker1", "8_92");
                    put("biker2", "8_92");
                    put("biker3", "8_92");
                    put("biker4", "8_92");
                    put("imperial", "1_180");
                }});
    }
}
