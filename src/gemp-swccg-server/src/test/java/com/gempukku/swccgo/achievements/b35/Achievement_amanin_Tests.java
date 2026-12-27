package com.gempukku.swccgo.achievements.b35;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Amanin (amanin), Species, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more Amanin on table."
 * <p>
 * Two copies wait on table. The third is deployed, which is when the board is checked.
 */
public class Achievement_amanin_Tests {
    private static final String ID = "amanin";

    private static VirtualTableScenario table() {
        return B35Table.open(
                new HashMap<>() {{
                    put("opp", "6_93"); // Amanin belonging to the other player
                }},
                new HashMap<>() {{
                    put("c1", "6_93"); // Amanin
                    put("c2", "6_93"); // Amanin
                    put("c3", "6_93"); // Amanin
                    put("amanaman", "6_92"); // Amanaman
                    put("other", "2_104"); // Rodian
                }});
    }

    @Test
    public void CatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Amanin", row.name());
        assertEquals("You have 3 or more Amanin on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TheThirdCopyEarnsItForThatPlayerOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("c1"), scn.GetDSCard("c2"));
        awards.AssertNobodyEarned(ID);

        B35Table.darkDeploys(scn, scn.GetDSCard("c3"), site, 10);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void TwoCopiesAndAnotherSpeciesDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("c1"), scn.GetDSCard("c2"));
        awards.AssertNobodyEarned(ID);

        B35Table.darkDeploys(scn, scn.GetDSCard("other"), site, 10);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AnOpponentsCopyDoesNotCount() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("c1"), scn.GetDSCard("c2"), scn.GetLSCard("opp"));
        awards.AssertNobodyEarned(ID);

        B35Table.darkDeploys(scn, scn.GetDSCard("other"), site, 10);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AmanamanAsTheThirdCopyEarnsIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("c1"), scn.GetDSCard("c2"));
        awards.AssertNobodyEarned(ID);

        // Amanaman is the same species.
        B35Table.darkDeploys(scn, scn.GetDSCard("amanaman"), site, 10);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
