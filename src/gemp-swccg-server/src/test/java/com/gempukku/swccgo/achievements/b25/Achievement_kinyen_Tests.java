package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Kinyen (kinyen), People, 3 points, Generic.
 * Catalog wording: "You have 3 or more Gran on table."
 * <p>
 * The first cards wait at Dark's Tatooine: Marketplace (put there before the moment); the last one is deployed there
 * from hand, which is when the board is checked.
 */
public class Achievement_kinyen_Tests {
    private static final String ID = "kinyen";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("gran1", "6_17"); // Gran
                    put("gran2", "6_17"); // Gran
                    put("operative", "7_6"); // Bothawui Operative (Gran)
                    put("rebel", "1_28"); // Rebel Trooper (Alderaanian)
                }},
                new HashMap<>() {{
                    put("aksmoe", "12_97"); // Aks Moe (Gran)
                    put("baskol", "12_98"); // Baskol Yeesrim (Gran)
                    put("reeyees", "6_121"); // Ree-Yees (Gran)
                    put("rodian", "2_104"); // Rodian
                }});
    }

    @Test
    public void KinyenCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Kinyen", row.name());
        assertEquals("You have 3 or more Gran on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ReeYeesAsTheThirdGranEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("aksmoe"), scn.GetDSCard("baskol"));
        awards.AssertNobodyEarned(ID);

        // Aks Moe and Baskol Yeesrim on table; Ree-Yees is the 3rd Gran.
        B25Table.darkDeploys(scn, scn.GetDSCard("reeyees"), marketplace, 8);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void ABothawuiOperativeAsTheThirdGranEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("gran1"), scn.GetLSCard("gran2"));
        awards.AssertNobodyEarned(ID);

        // 2 Gran on table; the Bothawui Operative is a Gran too.
        B25Table.lightDeploys(scn, scn.GetLSCard("operative"), marketplace, 8);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoGranAndARodianDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("aksmoe"), scn.GetDSCard("baskol"));
        awards.AssertNobodyEarned(ID);

        // 2 Gran; the 3rd character is a Rodian.
        B25Table.darkDeploys(scn, scn.GetDSCard("rodian"), marketplace, 8);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoGranAndAnOpponentsGranDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("aksmoe"), scn.GetLSCard("gran1"));
        awards.AssertNobodyEarned(ID);

        // Dark's Aks Moe and Ree-Yees make 2; Light's Gran is a Gran, but not Dark's.
        B25Table.darkDeploys(scn, scn.GetDSCard("reeyees"), marketplace, 8);

        awards.AssertNobodyEarned(ID);
    }
}
