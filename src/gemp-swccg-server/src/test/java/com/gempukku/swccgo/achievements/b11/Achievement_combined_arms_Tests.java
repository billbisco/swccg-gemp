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
 * Combined Arms (combined-arms), Ships and places, 5 points, Generic.
 * Catalog wording: "You deploy a combat vehicle, a transport vehicle, a shuttle vehicle and a creature vehicle in
 * one game."
 * <p>
 * Light, at Hoth: North Ridge (4th Marker) (3_62): Snowspeeder (3_69, combat), Luke's X-34 Landspeeder (1_149,
 * transport), Incom T-16 Skyhopper (2_75, shuttle), Tauntaun (3_70, creature; deploys only on Hoth).
 * Dark, at Tatooine: Jundland Wastes (1_293): Speeder Bike (8_169, combat), Ubrikkian 9000 Z001 (1_310, transport),
 * Bespin Motors Void Spider THX 1138 (2_156, shuttle), Dewback (7_312, creature; deploys only to Tatooine or a desert).
 */
public class Achievement_combined_arms_Tests {
    private static final String ID = "combined-arms";

    @Test
    public void CombinedArmsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Combined Arms", row.name());
        assertEquals("You deploy a combat vehicle, a transport vehicle, a shuttle vehicle and a creature vehicle in one game.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightDeployingAllFourKindsOverTwoTurnsEarnsItOnceForLightOnly() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        scn.MoveLocationToTable(ridge);
        var awards = AchievementRecorder.attach(scn);

        // First Light turn: the combat vehicle only.
        scn.MoveCardsToLSHand(scn.GetLSCard("snowspeeder"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(2);
        lightDeploys(scn, scn.GetLSCard("snowspeeder"), ridge);
        awards.AssertNotEarned(scn.LS, ID);

        // Next Light turn: transport, shuttle, then the creature vehicle completes the set.
        scn.MoveCardsToLSHand(scn.GetLSCard("x34"), scn.GetLSCard("t16"), scn.GetLSCard("tauntaun"), scn.GetLSCard("snowspeeder2"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        // Deploy costs: X-34 2 + T-16 2 + Tauntaun 1 + Snowspeeder 2 = 7.
        scn.LSActivateForceCheat(7);
        lightDeploys(scn, scn.GetLSCard("x34"), ridge);
        lightDeploys(scn, scn.GetLSCard("t16"), ridge);
        awards.AssertNotEarned(scn.LS, ID);
        lightDeploys(scn, scn.GetLSCard("tauntaun"), ridge);

        assertEquals(1, awards.Count(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);

        // A second combat vehicle afterwards does not earn it again.
        lightDeploys(scn, scn.GetLSCard("snowspeeder2"), ridge);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void DarkDeployingAllFourKindsEarnsItForDarkOnly() {
        var scn = scenario();
        scn.StartGame();
        var wastes = scn.GetDSCard("wastes");
        scn.MoveLocationToTable(wastes);
        scn.MoveCardsToDSHand(scn.GetDSCard("bike"), scn.GetDSCard("ubrikkian"), scn.GetDSCard("voidspider"), scn.GetDSCard("dewback"));
        var awards = AchievementRecorder.attach(scn);

        // Deploy costs: Speeder Bike 1 + Ubrikkian 2 + Void Spider 2 + Dewback 2 = 7.
        scn.DSActivateForceCheat(7);
        scn.SkipToPhase(Phase.DEPLOY);
        darkDeploys(scn, scn.GetDSCard("bike"), wastes);
        darkDeploys(scn, scn.GetDSCard("ubrikkian"), wastes);
        darkDeploys(scn, scn.GetDSCard("voidspider"), wastes);
        awards.AssertNotEarned(scn.DS, ID);
        darkDeploys(scn, scn.GetDSCard("dewback"), wastes);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeKindsAndASecondCombatVehicleEarnNothing() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        scn.MoveLocationToTable(ridge);
        // No creature vehicle: combat, transport, shuttle, and another combat vehicle.
        scn.MoveCardsToLSHand(scn.GetLSCard("snowspeeder"), scn.GetLSCard("x34"), scn.GetLSCard("t16"), scn.GetLSCard("snowspeeder2"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.DEPLOY);
        // Deploy costs: 2 + 2 + 2 + 2 = 8.
        scn.LSActivateForceCheat(8);
        lightDeploys(scn, scn.GetLSCard("snowspeeder"), ridge);
        lightDeploys(scn, scn.GetLSCard("x34"), ridge);
        lightDeploys(scn, scn.GetLSCard("t16"), ridge);
        lightDeploys(scn, scn.GetLSCard("snowspeeder2"), ridge);

        awards.AssertNobodyEarned(ID);
    }

    /** Light deploys {@code card} from hand to {@code where}; the deploy phase goes on. */
    private static void lightDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where) {
        scn.LSDeployCard(card);
        scn.LSChooseCard(where);
        scn.PassAllResponses();
        assertTrue(card.getZone().isInPlay());
        // Dark has its turn to act in Light's deploy phase and passes.
        scn.DSPass();
    }

    /** Dark deploys {@code card} from hand to {@code where}; the deploy phase goes on. */
    private static void darkDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where) {
        scn.DSDeployCard(card);
        scn.DSChooseCard(where);
        scn.PassAllResponses();
        assertTrue(card.getZone().isInPlay());
        // Light has its turn to act in Dark's deploy phase and passes.
        scn.LSPass();
    }

    private static VirtualTableScenario scenario() {
        return B11Table.open(
                new HashMap<>() {{
                    put("ridge", "3_62");
                    put("snowspeeder", "3_69");
                    put("snowspeeder2", "3_69");
                    put("x34", "1_149");
                    put("t16", "2_75");
                    put("tauntaun", "3_70");
                }},
                new HashMap<>() {{
                    put("wastes", "1_293");
                    put("bike", "8_169");
                    put("ubrikkian", "1_310");
                    put("voidspider", "2_156");
                    put("dewback", "7_312");
                }});
    }
}
