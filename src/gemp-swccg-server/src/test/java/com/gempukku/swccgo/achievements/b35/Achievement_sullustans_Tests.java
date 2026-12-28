package com.gempukku.swccgo.achievements.b35;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Sullustans (sullustans), Species, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Sullustans on table."
 * <p>
 * The printed Sullustans are Nien Nunb and Ten Numb. Both on table is still one short.
 */
public class Achievement_sullustans_Tests {
    private static final String ID = "sullustans";

    private static VirtualTableScenario table() {
        return B35Table.open(
                new HashMap<>() {{
                    put("nien", "9_28"); // Nien Nunb
                    put("ten", "9_29"); // Ten Numb
                    put("other", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("rodian", "2_104"); // Rodian
                }});
    }

    @Test
    public void CatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Sullustans", row.name());
        assertEquals("You have 3 or more Sullustans on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void NienNunbAndTenNumbDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("nien"), scn.GetLSCard("ten"));
        awards.AssertNobodyEarned(ID);

        B35Table.lightDeploys(scn, scn.GetLSCard("other"), site, 10);

        awards.AssertNobodyEarned(ID);
    }
}
