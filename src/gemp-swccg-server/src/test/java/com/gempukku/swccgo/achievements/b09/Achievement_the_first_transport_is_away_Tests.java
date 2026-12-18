package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * The First Transport Is Away! (the-first-transport-is-away), Force, 5 points, Light Side.
 * Catalog wording: "Your Medium Transport reaches The First Transport Is Away! and you retrieve Force."
 * <p>
 * The Utinni Effect deploys on Ord Mantell and targets Luminous, a Medium Transport at Hoth: Echo Docking Bay.
 * X (twice the passengers aboard when it deploys) is set then. Luminous takes off to the Hoth system, then makes the
 * hyperspeed jump to Ord Mantell, where it reaches the Effect: Light retrieves X Force.
 */
public class Achievement_the_first_transport_is_away_Tests {
    private static final String ID = "the-first-transport-is-away";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("first", "3_39");       // The First Transport Is Away!
                    put("luminous", "9_77");    // Luminous, a Medium Transport
                    put("hoth", "3_55");        // Hoth system
                    put("ord", "3_64");         // Ord Mantell system
                    put("dockingBay", "3_59");  // Hoth: Echo Docking Bay
                    put("rebel", "1_28");       // Rebel Trooper, the passenger
                }},
                new HashMap<>() {{
                }});
    }

    @Test
    public void TheFirstTransportIsAwayCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The First Transport Is Away!", row.name());
        assertEquals("Your Medium Transport reaches The First Transport Is Away! and you retrieve Force.", row.description());
        assertEquals(5, row.points());
        assertEquals("Force", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void LuminousWithOnePassengerReachingOrdMantellEarnsItForLightOnly() {
        var scn = table();
        var awards = start(scn);
        var luminous = scn.GetLSCard("luminous");
        scn.MoveCardsToLSHand(scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(2);
        scn.LSDeployCard(scn.GetLSCard("rebel"));
        scn.LSChooseCard(luminous);     // as a passenger
        scn.PassAllResponses();
        scn.DSPass();

        flyLuminousToOrdMantell(scn);
        // X = 2 x 1 passenger: 2 of the 3 Lost Pile cards come back.
        assertEquals(1, scn.GetLSLostPileCount());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LuminousWithNoPassengersReachingOrdMantellRetrievesNothingAndDoesNotEarnIt() {
        var scn = table();
        var awards = start(scn);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(1);

        flyLuminousToOrdMantell(scn);
        // X = 2 x 0 passengers: nothing comes back.
        assertEquals(3, scn.GetLSLostPileCount());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("hoth"), scn.GetLSCard("first")));

        awards.AssertNobodyEarned(ID);
    }

    /** Hoth: Echo Docking Bay, Hoth and Ord Mantell on table, Luminous at the docking bay, 3 cards in Light's Lost Pile. */
    private static AchievementRecorder start(VirtualTableScenario scn) {
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLSHand(scn.GetLSCard("first"));
        scn.MoveLocationToTable(scn.GetLSCard("dockingBay"));
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveLocationToTable(scn.GetLSCard("ord"));
        scn.MoveCardsToLocation(scn.GetLSCard("dockingBay"), scn.GetLSCard("luminous"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        return awards;
    }

    /**
     * In Light's deploy phase: deploy the Utinni Effect on Ord Mantell targeting Luminous; take off to Hoth that turn,
     * and make the hyperspeed jump to Ord Mantell next turn.
     */
    private static void flyLuminousToOrdMantell(VirtualTableScenario scn) {
        var first = scn.GetLSCard("first");
        var luminous = scn.GetLSCard("luminous");
        var hoth = scn.GetLSCard("hoth");
        var ord = scn.GetLSCard("ord");
        scn.LSPlayCard(first);
        scn.LSChooseCard(ord);
        scn.LSChooseCard(luminous);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(ord, first));

        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(luminous, "Take off");
        scn.LSChooseCard(hoth);
        scn.PassAllResponses();
        assertTrue(scn.CardsAtLocation(hoth, luminous));

        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(luminous, "hyperspeed");
        scn.LSChooseCard(ord);
        scn.PassAllResponses();
        assertTrue(scn.CardsAtLocation(ord, luminous));
    }
}
