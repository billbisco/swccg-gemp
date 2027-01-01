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
 * Scout Walkers (scout-walkers), Plays, 3 points, Generic.
 * Catalog wording: "Your AT-ST reacts to a battle or Force drain."
 * <p>
 * Hoth: Defensive Perimeter (3rd Marker) (3_56) and Hoth: North Ridge (4th Marker) (3_62) are adjacent. The battle is
 * at North Ridge, between a Snowtrooper (3_91) and an Echo Base Trooper (3_6).
 * Dark: Blizzard Scout 1 (3_156, an AT-ST with a permanent pilot, "May move as a 'react.'") reacts from the
 * Defensive Perimeter. Near miss: a Speeder Bike (8_169, "May move as a 'react'") piloted by a Biker Scout Trooper
 * (8_92) reacts instead.
 * Light: Free Ride (8_52) steals Tempest Scout 1 (8_172, an AT-ST, "May move as a 'react' for free") at the Defensive
 * Perimeter, which Light controls with a second Echo Base Trooper; a Rebel Pilot (1_27) then pilots it.
 */
public class Achievement_scout_walkers_Tests {
    private static final String ID = "scout-walkers";

    @Test
    public void ScoutWalkersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Scout Walkers", row.name());
        assertEquals("Your AT-ST reacts to a battle or Force drain.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void BlizzardScout1ReactingEarnsItForDarkOnly() {
        var scn = scenario();
        var awards = setUp(scn);
        var scout = scn.GetDSCard("scout");
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scout);

        darkReacts(scn, scout);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ASpeederBikeReactingEarnsNothing() {
        var scn = scenario();
        var awards = setUp(scn);
        var bike = scn.GetDSCard("bike");
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), bike);
        scn.BoardAsPilot(bike, scn.GetDSCard("biker"));

        darkReacts(scn, bike);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AStolenTempestScout1ReactingEarnsItForLightOnly() {
        var scn = scenario();
        var awards = setUp(scn);
        var perimeter = scn.GetLSCard("perimeter");
        var ridge = scn.GetLSCard("ridge");
        var tempest = scn.GetDSCard("tempest");
        scn.MoveCardsToLocation(perimeter, tempest, scn.GetLSCard("trooper2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("freeRide"));

        // Light's control phase: Free Ride steals the unpiloted Tempest Scout 1 at the site Light controls.
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("freeRide"), "Steal vehicle");
        scn.LSChooseCard(tempest);
        scn.PassAllResponses();
        assertEquals(scn.LS, tempest.getOwner());
        scn.BoardAsPilot(tempest, scn.GetLSCard("pilot"));

        // Dark's turn: Dark battles at North Ridge; Light's Tempest Scout 1 reacts there for free.
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(ridge);
        scn.LSUseCardAction(tempest, "react");
        scn.LSChooseCard(ridge);
        scn.PassAllResponses();
        // The Rebel Pilot aboard could embark first; Light moves the walker as it is.
        scn.LSExpectDecision("Perform a movement before regular move");
        scn.LSPass();
        scn.PassAllResponses();
        assertEquals(ridge, tempest.getAtLocation());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** The Snowtrooper and an Echo Base Trooper at North Ridge; the other cards wait at the Defensive Perimeter. */
    private static AchievementRecorder setUp(VirtualTableScenario scn) {
        scn.StartGame();
        var perimeter = scn.GetLSCard("perimeter");
        var ridge = scn.GetLSCard("ridge");
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, scn.GetDSCard("snowtrooper"), scn.GetLSCard("trooper"));
        return AchievementRecorder.attach(scn);
    }

    /** Light battles at North Ridge in its turn; Dark's {@code vehicle} reacts from the Defensive Perimeter. */
    private static void darkReacts(VirtualTableScenario scn, PhysicalCardImpl vehicle) {
        var ridge = scn.GetLSCard("ridge");
        scn.DSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(ridge);
        scn.DSUseCardAction(vehicle, "react");
        scn.DSChooseCard(ridge);
        scn.PassAllResponses();
        assertEquals(ridge, vehicle.getAtLocation());
    }

    private static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>() {{
                    put("perimeter", "3_56");
                    put("ridge", "3_62");
                    put("trooper", "3_6");
                    put("trooper2", "3_6");
                    put("freeRide", "8_52");
                    put("pilot", "1_27");
                }},
                new HashMap<>() {{
                    put("snowtrooper", "3_91");
                    put("scout", "3_156");
                    put("bike", "8_169");
                    put("biker", "8_92");
                    put("tempest", "8_172");
                }});
    }
}
