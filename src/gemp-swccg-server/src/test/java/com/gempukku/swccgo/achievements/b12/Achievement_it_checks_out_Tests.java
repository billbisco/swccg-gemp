package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * It Checks Out (it-checks-out), Ships and places, 1 point, Light Side.
 * Catalog wording: "You deploy Tydirium."
 * Light deploys Tydirium (8_79) from hand to Endor (8_68) in its deploy phase, with Han Solo (1_11) aboard as its pilot.
 * Near miss: Light deploys a Y-wing (1_147) there instead.
 */
public class Achievement_it_checks_out_Tests {
    private static final String ID = "it-checks-out";

    /** Light deploys {@code ship} from hand to the Endor system and pays for it. */
    private static VirtualTableScenario deploy(String ship) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("endor", "8_68", "tydirium", "8_79", "ywing", "1_147", "han", "1_11"),
                Map.of());
        scn.StartGame();
        var endor = scn.GetLSCard("endor");
        var card = scn.GetLSCard(ship);
        scn.MoveLocationToTable(endor);
        scn.MoveCardsToLSHand(card, scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(6);
        return scn;
    }

    @Test
    public void ItChecksOutCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("It Checks Out", row.name());
        assertEquals("You deploy Tydirium.", row.description());
        assertEquals(1, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void DeployingTydiriumEarnsItForLightOnly() {
        var scn = deploy("tydirium");
        var awards = AchievementRecorder.attach(scn);
        var tydirium = scn.GetLSCard("tydirium");

        // Light has no presence at Endor, so the unpiloted Tydirium deploys with a pilot aboard.
        scn.LSDeployCard(tydirium);
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.LSChooseCard(scn.GetLSCard("endor"));
        scn.PassAllResponses();

        assertEquals(scn.GetLSCard("endor"), scn.game().getModifiersQuerying().getLocationThatCardIsAt(scn.gameState(), tydirium));
        assertTrue(scn.IsAboardAsPilot(tydirium, scn.GetLSCard("han")));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DeployingAYwingEarnsNothing() {
        var scn = deploy("ywing");
        var awards = AchievementRecorder.attach(scn);
        var ywing = scn.GetLSCard("ywing");

        scn.LSDeployCard(ywing);
        scn.LSChooseCard(scn.GetLSCard("endor"));
        scn.PassAllResponses();

        assertEquals(scn.GetLSCard("endor"), scn.game().getModifiersQuerying().getLocationThatCardIsAt(scn.gameState(), ywing));
        awards.AssertNobodyEarned(ID);
    }
}
