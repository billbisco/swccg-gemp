package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * New Order (new-order), Ships and places, 3 points, Generic.
 * Catalog wording: "You change the order of the sites on the table."
 * Dark: Retract The Bridge (2_138) rearranges the interior Death Star sites (Detention Block Corridor and War Room).
 * Light: General Solomahal (1263_022) rearranges the Blockade Flagship sites (Docking Bay and Hallway).
 * Each row is placed with the second site on the left. Choosing the same order again changes nothing.
 */
public class Achievement_new_order_Tests {
    private static final String ID = "new-order";

    private VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("general", "1263_22", "dock", "14_48")),
                new HashMap<>(Map.of("retract", "2_138", "corridor", "1_284", "warRoom", "1_287", "hallway", "13_57")),
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        return scn;
    }

    /** Dark plays Retract The Bridge (2 Force for 2 sites) and picks {@code leftmost} as the new left site. */
    private static void darkRetractsTheBridge(VirtualTableScenario scn, PhysicalCardImpl leftmost) {
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToDSHand(scn.GetDSCard("retract"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(warRoom.getLocationZoneIndex() < corridor.getLocationZoneIndex());
        scn.DSPlayCard(scn.GetDSCard("retract"), "Rearrange interior Death Star sites");
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose sites in order from left to right");
        // With two sites, the second falls into place.
        scn.DSChooseCard(leftmost);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Deploy action");
    }

    @Test
    public void NewOrderCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("New Order", row.name());
        assertEquals("You change the order of the sites on the table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void RetractTheBridgeSwappingTheDeathStarSitesEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var corridor = scn.GetDSCard("corridor");

        darkRetractsTheBridge(scn, corridor);

        assertTrue(corridor.getLocationZoneIndex() < scn.GetDSCard("warRoom").getLocationZoneIndex());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SolomahalSwappingTheFlagshipSitesEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var dock = scn.GetLSCard("dock");
        var hallway = scn.GetDSCard("hallway");
        scn.MoveLocationToTable(dock);
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("general"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(hallway.getLocationZoneIndex() < dock.getLocationZoneIndex());

        scn.LSUseCardAction(scn.GetLSCard("general"), "Rearrange all Blockade Flagship sites");
        scn.LSExpectDecision("Choose sites in order from left to right");
        scn.LSChooseCard(dock);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose Control action");

        assertTrue(dock.getLocationZoneIndex() < hallway.getLocationZoneIndex());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void RetractTheBridgeKeepingTheSameOrderEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var warRoom = scn.GetDSCard("warRoom");

        // The War Room is already on the left: choosing it first keeps the order.
        darkRetractsTheBridge(scn, warRoom);

        assertTrue(warRoom.getLocationZoneIndex() < scn.GetDSCard("corridor").getLocationZoneIndex());
        awards.AssertNobodyEarned(ID);
    }
}
