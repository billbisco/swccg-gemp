package com.gempukku.swccgo.achievements.b35;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Chadra-Fans (chadra-fans), Species, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Chadra-Fans on table."
 * <p>
 * Two copies wait on table. The third is deployed, which is when the board is checked.
 */
public class Achievement_chadra_fans_Tests {
    private static final String ID = "chadra-fans";

    private static VirtualTableScenario table() {
        return B35Table.open(
                new HashMap<>() {{
                    put("c1", "6_9"); // Chadra-Fans
                    put("c2", "6_9"); // Chadra-Fans
                    put("c3", "6_9"); // Chadra-Fans
                    put("other", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("opp", "6_9"); // Chadra-Fans belonging to the other player
                }});
    }

    @Test
    public void CatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Chadra-Fans", row.name());
        assertEquals("You have 3 or more Chadra-Fans on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TheThirdCopyEarnsItForThatPlayerOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("c1"), scn.GetLSCard("c2"));
        awards.AssertNobodyEarned(ID);

        B35Table.lightDeploys(scn, scn.GetLSCard("c3"), site, 10);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoCopiesAndAnotherSpeciesDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("c1"), scn.GetLSCard("c2"));
        awards.AssertNobodyEarned(ID);

        B35Table.lightDeploys(scn, scn.GetLSCard("other"), site, 10);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AnOpponentsCopyDoesNotCount() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("c1"), scn.GetLSCard("c2"), scn.GetDSCard("opp"));
        awards.AssertNobodyEarned(ID);

        B35Table.lightDeploys(scn, scn.GetLSCard("other"), site, 10);

        awards.AssertNobodyEarned(ID);
    }
}
