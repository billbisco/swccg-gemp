package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Oota Goota, Solo? (oota-goota-solo), People, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more Rodians on table."
 * <p>
 * Two Rodians wait at Tatooine: Marketplace; Dark deploys one more character there.
 */
public class Achievement_oota_goota_solo_Tests {
    private static final String ID = "oota-goota-solo";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{

                }},
                new HashMap<>() {{
                    put("rodian1", "2_104");     // Rodian (A New Hope)
                    put("rodian2", "2_104");
                    put("rodian3", "2_104");
                    put("chevin", "6_099");     // Chevin (Jabba's Palace): not a Rodian
                }});
    }

    @Test
    public void OotaGootaSoloCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Oota Goota, Solo?", row.name());
        assertEquals("You have 3 or more Rodians on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThirdRodianDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("rodian1"), scn.GetDSCard("rodian2"));
        awards.AssertNobodyEarned(ID);

        // A third Rodian deploys for 2: 3 Rodians on table.
        B04Table.darkDeploys(scn, scn.GetDSCard("rodian3"), site, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoRodiansAndAChevinDoNotEarnIt() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("rodian1"), scn.GetDSCard("rodian2"));

        // A Chevin deploys for 3: still only 2 Rodians.
        B04Table.darkDeploys(scn, scn.GetDSCard("chevin"), site, 3);

        awards.AssertNobodyEarned(ID);
    }
}
