package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Money Well Spent (money-well-spent), Plays, 1 point, Generic.
 * Catalog wording: "You play or deploy every card you bought with starting credits (2 or more cards) in one game."
 * Premiere - Reflections Gold with a 5-credit budget. Light buys Aim High (15_22) and Crash Site Memorial (15_31) and
 * deploys both on table in its first deploy phase; Dark buys Crossfire (15_177) and Expand The Empire (15_181) and
 * deploys both (Expand The Empire on Dark's starting site). Near miss: Light deploys only Aim High.
 */
public class Achievement_money_well_spent_Tests {
    private static final String ID = "money-well-spent";

    private static VirtualTableScenario scenario() {
        return CreditsHarness.scenario(Map.of("aimHigh", "15_22", "gift", "15_20", "memorial", "15_31", "revolution", "15_48"), Map.of("crossfire", "15_177", "searchAndDestroy", "15_207", "precautions", "15_208", "expand", "15_181"));
    }

    @Test
    public void DeployingBothBoughtEffectsEarnsItForLightOnly() {
        var scn = scenario();
        var awards = AchievementRecorder.attach(scn);
        CreditsHarness.start(scn);
        CreditsHarness.lightBuys(scn, "aimHigh", "memorial");
        CreditsHarness.darkBuys(scn);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("aimHigh"));
        scn.PassAllResponses();
        awards.AssertNobodyEarned(ID);
        // Dark passes its deploy action; Light deploys the second Effect.
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("memorial"));
        scn.PassAllResponses();

        assertEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("aimHigh").getZone());
        assertEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("memorial").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DeployingBothBoughtEffectsEarnsItForDarkOnly() {
        var scn = scenario();
        var awards = AchievementRecorder.attach(scn);
        CreditsHarness.start(scn);
        CreditsHarness.lightBuys(scn);
        CreditsHarness.darkBuys(scn, "crossfire", "expand");

        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("crossfire"));
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("expand"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();

        assertEquals(Zone.SIDE_OF_TABLE, scn.GetDSCard("crossfire").getZone());
        assertEquals(scn.GetDSStartingLocation(), scn.GetDSCard("expand").getAttachedTo());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingOnlyOneOfTheTwoEarnsNothing() {
        var scn = scenario();
        var awards = AchievementRecorder.attach(scn);
        CreditsHarness.start(scn);
        CreditsHarness.lightBuys(scn, "aimHigh", "memorial");
        CreditsHarness.darkBuys(scn);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("aimHigh"));
        scn.PassAllResponses();

        assertEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("aimHigh").getZone());
        assertEquals(Zone.HAND, scn.GetLSCard("memorial").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void MoneyWellSpentCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Money Well Spent", row.name());
        assertEquals("You play or deploy every card you bought with starting credits (2 or more cards) in one game.", row.description());
        assertEquals(1, row.points());
        assertEquals("Plays", row.group());
        assertEquals("Generic", row.side());
    }
}
