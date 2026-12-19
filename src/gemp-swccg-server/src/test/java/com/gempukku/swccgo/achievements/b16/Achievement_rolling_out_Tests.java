package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Rolling Out (rolling-out), Plays, 1 point, Generic.
 * Catalog wording: "You deploy a combat vehicle from your Reserve Deck with Combined Fleet Action or Battle Deployment."
 * Dark: Battle Deployment (9_92) deploys an Imperial Walker (104_5) from Reserve Deck to Tatooine: Marketplace.
 * Light: Combined Fleet Action (9_2) deploys a Snowspeeder (3_69) from Reserve Deck to Tatooine: Mos Eisley (1_133).
 * Near miss: with Battle Deployment on table, Dark deploys the same Imperial Walker from hand.
 * Hook: Battle Deployment and Combined Fleet Action report the card fact order-vehicle-deployed for the vehicle.
 */
public class Achievement_rolling_out_Tests {
    private static final String ID = "rolling-out";

    private static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of("cfa", "9_2", "snowspeeder", "3_69", "mosEisley", "1_133"),
                Map.of("deployment", "9_92", "walker", "104_5"));
        scn.StartGame();
        return scn;
    }

    @Test
    public void BattleDeploymentDeployingAWalkerEarnsItForDarkOnly() {
        var scn = ready();
        var walker = scn.GetDSCard("walker");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("deployment"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(4);
        scn.MoveCardsToTopOfDSReserveDeck(walker);
        scn.DSUseCardAction(scn.GetDSCard("deployment"));
        scn.DSChooseCard(walker);
        // Tatooine: Marketplace is the only place it can go, so the game picks it.
        scn.PassAllResponses();

        assertTrue(scn.CardsAtLocation(scn.GetDSStartingLocation(), walker));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void CombinedFleetActionDeployingASnowspeederEarnsItForLightOnly() {
        var scn = ready();
        var snowspeeder = scn.GetLSCard("snowspeeder");
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("cfa"));
        scn.MoveLocationToTable(scn.GetLSCard("mosEisley"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.MoveCardsToTopOfLSReserveDeck(snowspeeder);
        scn.LSUseCardAction(scn.GetLSCard("cfa"));
        scn.LSChooseCard(snowspeeder);
        scn.LSChooseCard(scn.GetLSCard("mosEisley"));
        scn.PassAllResponses();

        assertTrue(scn.CardsAtLocation(scn.GetLSCard("mosEisley"), snowspeeder));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheSameWalkerDeployedFromHandEarnsNothing() {
        var scn = ready();
        var walker = scn.GetDSCard("walker");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("deployment"));
        var awards = AchievementRecorder.attach(scn);

        OrdersHarness.darkDeploys(scn, walker, scn.GetDSStartingLocation(), 4);

        assertTrue(scn.CardsAtLocation(scn.GetDSStartingLocation(), walker));
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void RollingOutCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Rolling Out", row.name());
        assertEquals("You deploy a combat vehicle from your Reserve Deck with Combined Fleet Action or Battle Deployment.", row.description());
        assertEquals(1, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Generic", row.side());
    }
}
