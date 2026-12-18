package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Imbalance (imbalance), Force group, 3 points, Dark Side.
 * Catalog wording: "Your Imbalance makes an opponent lose Force."
 * <p>
 * Imbalance answers a retrieval: GEMP offers it after each card retrieved, so after the first card X = 1 (see
 * RetrievalTable).
 */
public class Achievement_imbalance_Tests {
    private static final String ID = "imbalance";

    @Test
    public void ImbalanceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Imbalance", row.name());
        assertEquals("Your Imbalance makes an opponent lose Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ImbalanceMakesLightLoseForceEarningItForDarkOnly() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 5);
        scn.SkipToLSTurn(Phase.CONTROL);
        RetrievalTable.lightAllWingsAnsweredByImbalance(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ForceLostToAnotherCardDoesNotEarnIt() {
        var scn = RetrievalTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        RetrievalTable.setUp(scn);
        RetrievalTable.lightStarfighters(scn, 5);
        scn.SkipToLSTurn(Phase.CONTROL);
        // Light retrieves 5 and then loses 1 Force to Dark's Fear, not to Imbalance.
        RetrievalTable.lightAllWingsThenFear(scn);

        awards.AssertNobodyEarned(ID);
    }
}
