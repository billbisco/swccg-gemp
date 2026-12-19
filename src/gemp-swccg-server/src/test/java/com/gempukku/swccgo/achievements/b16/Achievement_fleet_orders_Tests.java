package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Fleet Orders (fleet-orders), Plays, 1 point, Generic.
 * Catalog wording: "You deploy an Admiral's Order."
 * Dark deploys Battle Deployment (9_92); Light deploys Combined Fleet Action (9_2). Each occupies the battleground
 * system Tatooine (1_289) with a TIE Fighter (1_304) or an X-wing (1_146), as an Admiral's Order requires.
 * Near miss: Dark deploys Battle Order (8_118), an Effect with a similar title, not an Admiral's Order.
 */
public class Achievement_fleet_orders_Tests {
    private static final String ID = "fleet-orders";

    private static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of("cfa", "9_2", "xwing", "1_146"),
                Map.of("deployment", "9_92", "battleOrder", "8_118", "tatooine", "1_289", "tie", "1_304"));
        scn.StartGame();
        // An Admiral's Order deploys only while you occupy a battleground system: both sides have a starship at Tatooine.
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        return scn;
    }

    @Test
    public void DarkDeployingBattleDeploymentEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        OrdersHarness.darkDeploysOnTable(scn, scn.GetDSCard("deployment"));

        assertEquals(Zone.SIDE_OF_TABLE, scn.GetDSCard("deployment").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightDeployingCombinedFleetActionEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        OrdersHarness.lightDeploysOnTable(scn, scn.GetLSCard("cfa"));

        assertEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("cfa").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DeployingTheEffectBattleOrderEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        OrdersHarness.darkDeploysOnTable(scn, scn.GetDSCard("battleOrder"));

        assertEquals(Zone.SIDE_OF_TABLE, scn.GetDSCard("battleOrder").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FleetOrdersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fleet Orders", row.name());
        assertEquals("You deploy an Admiral's Order.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }
}
