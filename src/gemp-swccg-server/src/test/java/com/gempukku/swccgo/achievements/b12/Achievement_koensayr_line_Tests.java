package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Koensayr Line (koensayr-line), Ships and places, 3 points, Light Side.
 * Catalog wording: "You retrieve a Y-wing with Koensayr Manufacturing."
 * Koensayr Manufacturing (7_67) is deployed on Ralltiir (2_65). In Light's control phase it retrieves a Y-wing (1_147)
 * from the Lost Pile. The Virtual combo card Incom Corporation &amp; Koensayr Manufacturing (1261_81), deployed on
 * Hoth: Echo Command Center (War Room) (3_57), retrieves a Y-wing the same way and counts too. Near miss: only an X-wing (1_146) is in the Lost Pile, so nothing can be retrieved.
 */
public class Achievement_koensayr_line_Tests {
    private static final String ID = "koensayr-line";

    private static VirtualTableScenario ready(String lost) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("koensayr", "7_67", "ralltiir", "2_65", "ywing", "1_147", "xwing", "1_146"),
                Map.of());
        scn.StartGame();
        var ralltiir = scn.GetLSCard("ralltiir");
        scn.MoveLocationToTable(ralltiir);
        scn.AttachCardsTo(ralltiir, scn.GetLSCard("koensayr"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard(lost));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void KoensayrLineCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Koensayr Line", row.name());
        assertEquals("You retrieve a Y-wing with Koensayr Manufacturing.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void RetrievingAYwingEarnsItForLightOnly() {
        var scn = ready("ywing");
        var awards = AchievementRecorder.attach(scn);
        var ywing = scn.GetLSCard("ywing");

        scn.LSUseCardAction(scn.GetLSCard("koensayr"), "Retrieve a Y-wing");
        scn.PassAllResponses();
        scn.LSChooseCard(ywing);
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_USED_PILE, ywing.getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void WithOnlyAnXwingLostNothingIsRetrievedAndNothingIsEarned() {
        var scn = ready("xwing");
        var awards = AchievementRecorder.attach(scn);

        scn.LSUseCardAction(scn.GetLSCard("koensayr"), "Retrieve a Y-wing");
        scn.PassAllResponses();
        // No Y-wing to choose: Light only sees its Lost Pile, then both players pass.
        scn.LSExpectDecision("Verify");
        scn.LSPass();
        scn.DSPass();

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("xwing").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void IncomCorporationAndKoensayrManufacturingRetrievingAYwingEarnsItForLightOnly() {
        var scn = SpaceBattleHarness.scenario(
                Map.of("combo", "1261_81", "warRoom", "3_57", "ywing", "1_147"),
                Map.of());
        scn.StartGame();
        var warRoom = scn.GetLSCard("warRoom");
        var ywing = scn.GetLSCard("ywing");
        scn.MoveLocationToTable(warRoom);
        scn.AttachCardsTo(warRoom, scn.GetLSCard("combo"));
        scn.MoveCardsToTopOfLSLostPile(ywing);
        scn.SkipToLSTurn(Phase.CONTROL);
        var awards = AchievementRecorder.attach(scn);

        scn.LSUseCardAction(scn.GetLSCard("combo"), "Retrieve a Y-wing or Z-95");
        scn.PassAllResponses();
        scn.LSChooseCard(ywing);
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_USED_PILE, ywing.getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
