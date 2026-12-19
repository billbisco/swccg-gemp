package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Paid In Full (paid-in-full), Plays, 1 point, Generic.
 * Catalog wording: "You spend all your starting credits on your opening hand."
 * Premiere - Reflections Gold with a 5-credit budget. Light buys Aim High (15_22, 2 credits) and A Gift (15_20, 3);
 * Dark buys Crossfire (15_177, 2) and Search And Destroy (15_207, 3). Near miss: Light buys only Aim High (2 of 5).
 */
public class Achievement_paid_in_full_Tests {
    private static final String ID = "paid-in-full";

    private static VirtualTableScenario scenario() {
        return CreditsHarness.scenario(Map.of("aimHigh", "15_22", "gift", "15_20", "memorial", "15_31", "revolution", "15_48"), Map.of("crossfire", "15_177", "searchAndDestroy", "15_207", "precautions", "15_208", "expand", "15_181"));
    }

    @Test
    public void SpendingAllFiveCreditsEarnsItForLightOnly() {
        var scn = scenario();
        var awards = AchievementRecorder.attach(scn);
        CreditsHarness.start(scn);

        // 2 + 3 = 5 credits: the whole budget.
        CreditsHarness.lightBuys(scn, "aimHigh", "gift");
        CreditsHarness.darkBuys(scn);

        assertEquals(Zone.HAND, scn.GetLSCard("aimHigh").getZone());
        assertEquals(Zone.HAND, scn.GetLSCard("gift").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SpendingAllFiveCreditsEarnsItForDarkOnly() {
        var scn = scenario();
        var awards = AchievementRecorder.attach(scn);
        CreditsHarness.start(scn);

        CreditsHarness.lightBuys(scn);
        // 2 + 3 = 5 credits.
        CreditsHarness.darkBuys(scn, "crossfire", "searchAndDestroy");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SpendingTwoOfFiveCreditsEarnsNothing() {
        var scn = scenario();
        var awards = AchievementRecorder.attach(scn);
        CreditsHarness.start(scn);

        CreditsHarness.lightBuys(scn, "aimHigh");
        CreditsHarness.darkBuys(scn);

        assertEquals(Zone.HAND, scn.GetLSCard("aimHigh").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void PaidInFullCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Paid In Full", row.name());
        assertEquals("You spend all your starting credits on your opening hand.", row.description());
        assertEquals(1, row.points());
        assertEquals("Plays", row.group());
        assertEquals("Generic", row.side());
    }
}
