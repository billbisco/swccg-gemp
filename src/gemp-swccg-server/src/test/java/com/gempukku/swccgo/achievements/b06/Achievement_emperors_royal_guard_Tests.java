package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Emperor's Royal Guard (emperors-royal-guard), Professions & Droids, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more Royal Guards on table."
 * <p>
 * Changed by Bill 22 Dec 2026: any 3 Royal Guards on table (unique ones count too), no Emperor needed. Royal Guard
 * (9_119): "Deploys only on Coruscant or to Emperor's site (or related site)." Two wait at Coruscant: Galactic Senate;
 * the third is deployed there.
 */
public class Achievement_emperors_royal_guard_Tests {
    private static final String ID = "emperors-royal-guard";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("emperor", "15_160");   // Emperor (Reflections Gold)
                    put("senate", "12_167");    // Coruscant: Galactic Senate (Dark)
                    put("guard1", "9_119");     // Royal Guard
                    put("guard2", "9_119");
                    put("guard3", "9_119");
                }});
    }

    @Test
    public void EmperorsRoyalGuardCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Emperor's Royal Guard", row.name());
        assertEquals("You have 3 or more Royal Guards on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThirdRoyalGuardWithoutTheEmperorEarnsItForDarkOnly() {
        var scn = table();
        var senate = scn.GetDSCard("senate");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, scn.GetDSCard("guard1"), scn.GetDSCard("guard2"));

        B06Table.darkDeploys(scn, scn.GetDSCard("guard3"), senate, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheEmperorWithTwoRoyalGuardsDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("emperor"), scn.GetDSCard("guard1"));

        // Only 2 Royal Guards: the Emperor no longer counts towards it.
        B06Table.darkDeploys(scn, scn.GetDSCard("guard2"), marketplace, 4);

        awards.AssertNobodyEarned(ID);
    }
}
