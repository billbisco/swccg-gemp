package com.gempukku.swccgo.achievements.b11;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Landspeed 6 (landspeed-6), Reach, 3 points, Generic.
 * Catalog wording: "You have a vehicle with landspeed 6 or more."
 * <p>
 * Speeder Bike (8_83 Light, 8_169 Dark) has landspeed 5. Light deploys Sensor Panel (2_29, "Adds 1 to power and
 * landspeed") on it; Dark deploys R4-M9 (Arfour-Emmnine) (1_193, "While aboard a non-creature vehicle, adds 1 to
 * power, maneuver and landspeed") aboard it, or plays Accelerate (8_134, "+1 landspeed of your speeder bike piloted
 * by a biker scout for remainder of turn") with a Biker Scout Trooper (8_92) piloting. The near miss puts Sensor
 * Panel on a Snowspeeder (3_69, landspeed 4): 5. All at Endor: Great Forest (8_165).
 */
public class Achievement_landspeed_6_Tests {
    private static final String ID = "landspeed-6";

    @Test
    public void Landspeed6CatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Landspeed 6", row.name());
        assertEquals("You have a vehicle with landspeed 6 or more.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SensorPanelOnASpeederBikeEarnsItForLightOnly() {
        var scn = scenario();
        scn.StartGame();
        var forest = scn.GetDSCard("forest");
        var bike = scn.GetLSCard("bike");
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, bike);
        var awards = AchievementRecorder.attach(scn);
        assertEquals(5, landspeed(scn, bike));

        lightDeploysSensorPanelOn(scn, bike);

        // 5 + 1 = 6.
        assertEquals(6, landspeed(scn, bike));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void R4M9AboardASpeederBikeEarnsItForDarkOnly() {
        var scn = scenario();
        scn.StartGame();
        var forest = scn.GetDSCard("forest");
        var bike = scn.GetDSCard("bike");
        var r4 = scn.GetDSCard("r4m9");
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, bike);
        scn.MoveCardsToDSHand(r4);
        var awards = AchievementRecorder.attach(scn);
        assertEquals(5, landspeed(scn, bike));

        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(r4);
        scn.DSChooseCard(bike);
        scn.PassAllResponses();
        assertEquals(bike, r4.getAttachedTo());

        // 5 + 1 = 6.
        assertEquals(6, landspeed(scn, bike));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AccelerateEarnsItForDarkWhenThePhaseEnds() {
        var scn = scenario();
        scn.StartGame();
        var forest = scn.GetDSCard("forest");
        var bike = scn.GetDSCard("bike");
        var accelerate = scn.GetDSCard("accelerate");
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, bike);
        scn.BoardAsPilot(bike, scn.GetDSCard("biker"));
        scn.MoveCardsToDSHand(accelerate);
        var awards = AchievementRecorder.attach(scn);

        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(accelerate);
        scn.DSChooseCard(bike);
        scn.PassAllResponses();

        // Accelerate: 5 + 1 = 6 for the rest of the turn. Seen when the control phase ends.
        assertEquals(6, landspeed(scn, bike));
        awards.AssertNotEarned(scn.DS, ID);
        scn.SkipToPhase(Phase.DEPLOY);
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SensorPanelOnASnowspeederEarnsNothing() {
        var scn = scenario();
        scn.StartGame();
        var forest = scn.GetDSCard("forest");
        var snowspeeder = scn.GetLSCard("snowspeeder");
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, snowspeeder);
        var awards = AchievementRecorder.attach(scn);

        lightDeploysSensorPanelOn(scn, snowspeeder);

        // 4 + 1 = 5: one short.
        assertEquals(5, landspeed(scn, snowspeeder));
        scn.SkipToLSTurn(Phase.MOVE);
        awards.AssertNobodyEarned(ID);
    }

    private static void lightDeploysSensorPanelOn(VirtualTableScenario scn, PhysicalCardImpl vehicle) {
        var panel = scn.GetLSCard("panel");
        scn.MoveCardsToLSHand(panel);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(2);
        scn.LSDeployCard(panel);
        scn.LSChooseCard(vehicle);
        scn.PassAllResponses();
        assertTrue(panel.getZone().isInPlay());
        assertEquals(vehicle, panel.getAttachedTo());
    }

    private static int landspeed(VirtualTableScenario scn, PhysicalCardImpl vehicle) {
        return Math.round(scn.game().getModifiersQuerying().getLandspeed(scn.gameState(), vehicle));
    }

    private static VirtualTableScenario scenario() {
        return B11Table.open(
                new HashMap<>() {{
                    put("bike", "8_83");
                    put("snowspeeder", "3_69");
                    put("panel", "2_29");
                }},
                new HashMap<>() {{
                    put("forest", "8_165");
                    put("bike", "8_169");
                    put("r4m9", "1_193");
                    put("biker", "8_92");
                    put("accelerate", "8_134");
                }});
    }
}
