package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Trade Federation (trade-federation), People, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more Neimoidians on table."
 * <p>
 * Two Neimoidians wait at Tatooine: Marketplace; a third is deployed. Neimoidian Pilot is non-unique.
 */
public class Achievement_trade_federation_Tests {
    private static final String ID = "trade-federation";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("nute", "12_112");      // Nute Gunray
                    put("pilot1", "12_111");    // Neimoidian Pilot
                    put("pilot2", "12_111");
                    put("droid", "14_80");      // Infantry Battle Droid: no Neimoidian
                }});
    }

    @Test
    public void TradeFederationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Trade Federation", row.name());
        assertEquals("You have 3 or more Neimoidians on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThirdNeimoidianDeployedEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("nute"), scn.GetDSCard("pilot1"));

        B06Table.darkDeploys(scn, scn.GetDSCard("pilot2"), marketplace, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoNeimoidiansAndABattleDroidDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("nute"), scn.GetDSCard("pilot1"));

        B06Table.darkDeploys(scn, scn.GetDSCard("droid"), marketplace, 3);

        awards.AssertNobodyEarned(ID);
    }
}
