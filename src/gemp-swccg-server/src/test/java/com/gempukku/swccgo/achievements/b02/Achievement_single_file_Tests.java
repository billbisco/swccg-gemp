package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Single File (single-file), People, 3 points, Dark Side.
 * Catalog wording: "You have 4 or more non-unique Tusken Raiders present at the same site."
 * <p>
 * Tusken Raider: "If you have four or more non-unique Tusken Raiders present, your total power here is +2." 3 Tusken
 * Raiders wait at Tatooine: Marketplace; Dark deploys a 4th there (or, for the near misses, URoRRuR'R'R, who is
 * unique, or the 4th Tusken Raider to another site).
 */
public class Achievement_single_file_Tests {
    private static final String ID = "single-file";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("camp", "1_292");       // Tatooine: Jawa Camp (Dark)
                    put("tusken1", "1_196");
                    put("tusken2", "1_196");
                    put("tusken3", "1_196");
                    put("tusken4", "1_196");
                    put("uro", "2_108");        // URoRRuR'R'R
                }});
    }

    @Test
    public void SingleFileCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Single File", row.name());
        assertEquals("You have 4 or more non-unique Tusken Raiders present at the same site.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void AFourthTuskenRaiderAtTheSiteEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("tusken1"), scn.GetDSCard("tusken2"), scn.GetDSCard("tusken3"));
        awards.AssertNobodyEarned(ID);

        B02Table.darkDeploys(scn, scn.GetDSCard("tusken4"), marketplace, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void URoRRuRRRAsTheFourthTuskenDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("tusken1"), scn.GetDSCard("tusken2"), scn.GetDSCard("tusken3"));

        // 4 Tusken Raiders present, but URoRRuR'R'R is unique: only 3 non-unique ones.
        B02Table.darkDeploys(scn, scn.GetDSCard("uro"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FourTuskenRaidersSplitOverTwoSitesDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var camp = scn.GetDSCard("camp");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("tusken1"), scn.GetDSCard("tusken2"), scn.GetDSCard("tusken3"));

        // The 4th non-unique Tusken Raider goes to the Jawa Camp: 3 at one site, 1 at the other.
        B02Table.darkDeploys(scn, scn.GetDSCard("tusken4"), camp, 4);

        awards.AssertNobodyEarned(ID);
    }
}
