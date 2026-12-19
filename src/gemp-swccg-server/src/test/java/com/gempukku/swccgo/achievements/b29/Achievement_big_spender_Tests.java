package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Big Spender (big-spender), Plays, 1 point, Generic.
 * Catalog wording: "You buy a card that costs 4 credits for your opening hand."
 * Premiere - Reflections Gold with a 5-credit budget. Light buys Revolution (15_48, 4 credits); Dark buys Security
 * Precautions (15_208, 4). Near miss: Light spends all 5 credits on A Gift (15_20, 3) and Aim High (15_22, 2).
 */
public class Achievement_big_spender_Tests {
    private static final String ID = "big-spender";

    private static VirtualTableScenario scenario() {
        return CreditsHarness.scenario(Map.of("aimHigh", "15_22", "gift", "15_20", "memorial", "15_31", "revolution", "15_48"), Map.of("crossfire", "15_177", "searchAndDestroy", "15_207", "precautions", "15_208", "expand", "15_181"));
    }

    @Test
    public void BuyingRevolutionEarnsItForLightOnly() {
        var scn = scenario();
        var awards = AchievementRecorder.attach(scn);
        CreditsHarness.start(scn);

        CreditsHarness.lightBuys(scn, "revolution");
        CreditsHarness.darkBuys(scn);

        assertEquals(Zone.HAND, scn.GetLSCard("revolution").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BuyingSecurityPrecautionsEarnsItForDarkOnly() {
        var scn = scenario();
        var awards = AchievementRecorder.attach(scn);
        CreditsHarness.start(scn);

        CreditsHarness.lightBuys(scn);
        CreditsHarness.darkBuys(scn, "precautions");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void BuyingAThreeAndATwoEarnsNothing() {
        var scn = scenario();
        var awards = AchievementRecorder.attach(scn);
        CreditsHarness.start(scn);

        CreditsHarness.lightBuys(scn, "gift", "aimHigh");
        CreditsHarness.darkBuys(scn);

        assertEquals(Zone.HAND, scn.GetLSCard("gift").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BigSpenderCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Big Spender", row.name());
        assertEquals("You buy a card that costs 4 credits for your opening hand.", row.description());
        assertEquals(1, row.points());
        assertEquals("Plays", row.group());
        assertEquals("Generic", row.side());
    }
}
