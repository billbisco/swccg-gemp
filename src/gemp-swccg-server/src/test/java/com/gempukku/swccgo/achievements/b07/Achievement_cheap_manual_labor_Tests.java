package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Cheap Manual Labor (cheap-manual-labor), People, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more Ugnaughts on table."
 * <p>
 * Two Ugnaughts wait at Tatooine: Marketplace; the third is deployed there.
 * Near miss: Dark has 2 Ugnaughts and Light's Grugnak (an Ugnaught) is on table; Dark deploys Labria.
 */
public class Achievement_cheap_manual_labor_Tests {
    private static final String ID = "cheap-manual-labor";

    private static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>() {{
                    put("grugnak", "11_3");     // Grugnak
                }},
                new HashMap<>() {{
                    put("ugnaught1", "5_105");     // Ugnaught
                    put("ugnaught2", "5_105");
                    put("ugnaught3", "5_105");
                    put("labria", "1_184");     // Labria
                }});
    }

    @Test
    public void CheapManualLaborCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Cheap Manual Labor", row.name());
        assertEquals("You have 3 or more Ugnaughts on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThirdUgnaughtDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("ugnaught1"), scn.GetDSCard("ugnaught2"));

        B07Table.darkDeploys(scn, scn.GetDSCard("ugnaught3"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoUgnaughtsAndAnOpponentsUgnaughtDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("grugnak"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("ugnaught1"), scn.GetDSCard("ugnaught2"));

        B07Table.darkDeploys(scn, scn.GetDSCard("labria"), site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
