package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Squid Heads (squid-heads), People, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more Quarren on table."
 * <p>
 * The first cards wait at Dark's Tatooine: Marketplace (put there before the moment); the last one is deployed there
 * from hand, which is when the board is checked.
 */
public class Achievement_squid_heads_Tests {
    private static final String ID = "squid-heads";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("tessek", "6_44"); // Tessek (Quarren)
                }},
                new HashMap<>() {{
                    put("tikkes", "12_122"); // Tikkes (Quarren)
                    put("quarren1", "6_120"); // Quarren
                    put("quarren2", "6_120"); // Quarren
                    put("rodian", "2_104"); // Rodian
                }});
    }

    @Test
    public void SquidHeadsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Squid Heads", row.name());
        assertEquals("You have 3 or more Quarren on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ASecondQuarrenCardAsTheThirdQuarrenEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("tikkes"), scn.GetDSCard("quarren1"));
        awards.AssertNobodyEarned(ID);

        // Tikkes and a Quarren on table; a 2nd Quarren is the 3rd.
        B25Table.darkDeploys(scn, scn.GetDSCard("quarren2"), marketplace, 8);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void TwoQuarrenAndARodianDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("tikkes"), scn.GetDSCard("quarren1"));
        awards.AssertNobodyEarned(ID);

        // 2 Quarren; the 3rd character is a Rodian.
        B25Table.darkDeploys(scn, scn.GetDSCard("rodian"), marketplace, 8);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoQuarrenAndAnOpponentsTessekDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("tikkes"), scn.GetLSCard("tessek"));
        awards.AssertNobodyEarned(ID);

        // Dark's Tikkes and a Quarren make 2; Light's Tessek is a Quarren, but not Dark's.
        B25Table.darkDeploys(scn, scn.GetDSCard("quarren1"), marketplace, 8);

        awards.AssertNobodyEarned(ID);
    }
}
