package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Massing Near Sullust (massing-near-sullust), Ships and places, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Star Cruisers on table."
 * Light has two Mon Calamari Star Cruisers (9_79) at Mon Calamari (9_59) and a third moves there from Sullust (9_60).
 * A third Star Cruiser at Sullust also earns it: the three need not share a system.
 * Near miss: a Corellian Corvette (1_140) moves there instead, or only two Star Cruisers are on table.
 * GEMP note: a Mon Calamari Star Cruiser could not be deployed from hand in this test scenario (no deploy action is
 * offered), so the moment is played as a move; the module checks both deploys and moves.
 */
public class Achievement_massing_near_sullust_Tests {
    private static final String ID = "massing-near-sullust";

    /** Mon Calamari (9_59) and Sullust (9_60) are on table; Light has two Mon Calamari Star Cruisers (9_79) at Mon Calamari. */
    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("monCalamari", "9_59", "sullust", "9_60", "cruiser1", "9_79", "cruiser2", "9_79", "cruiser3", "9_79", "corvette", "1_140"),
                Map.of());
        scn.StartGame();
        var monCalamari = scn.GetLSCard("monCalamari");
        scn.MoveLocationToTable(monCalamari);
        scn.MoveLocationToTable(scn.GetLSCard("sullust"));
        scn.MoveCardsToLocation(monCalamari, scn.GetLSCard("cruiser1"), scn.GetLSCard("cruiser2"));
        return scn;
    }

    /** In Light's move phase {@code ship} moves from Sullust to Mon Calamari (1 parsec, within its hyperspeed). */
    private static void moveToMonCalamari(VirtualTableScenario scn, PhysicalCardImpl ship) {
        scn.MoveCardsToLocation(scn.GetLSCard("sullust"), ship);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSActivateForceCheat(2);
        scn.LSMoveCard(ship, scn.GetLSCard("monCalamari"));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("monCalamari"), ship.getAtLocation());
    }

    @Test
    public void AThirdStarCruiserArrivingAtMonCalamariEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        moveToMonCalamari(scn, scn.GetLSCard("cruiser3"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AThirdStarCruiserArrivingEarnsItWhenTheCruisersAreAtTwoSystems() {
        var scn = FleetHarness.scenario(
                Map.of("monCalamari", "9_59", "sullust", "9_60", "cruiser1", "9_79", "cruiser2", "9_79", "cruiser3", "9_79"),
                Map.of());
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("monCalamari"));
        scn.MoveLocationToTable(scn.GetLSCard("sullust"));
        scn.MoveCardsToLocation(scn.GetLSCard("monCalamari"), scn.GetLSCard("cruiser1"));
        scn.MoveCardsToLocation(scn.GetLSCard("sullust"), scn.GetLSCard("cruiser2"));
        var awards = AchievementRecorder.attach(scn);

        moveToMonCalamari(scn, scn.GetLSCard("cruiser3"));

        assertEquals(scn.GetLSCard("monCalamari"), scn.GetLSCard("cruiser1").getAtLocation());
        assertEquals(scn.GetLSCard("sullust"), scn.GetLSCard("cruiser2").getAtLocation());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoStarCruisersOnTableEarnNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        moveToMonCalamari(scn, scn.GetLSCard("cruiser2"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ACorvetteArrivingBesideTwoStarCruisersEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        moveToMonCalamari(scn, scn.GetLSCard("corvette"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void MassingNearSullustCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Massing Near Sullust", row.name());
        assertEquals("You have 3 or more Star Cruisers on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
