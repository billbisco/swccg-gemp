package com.gempukku.swccgo.achievements.b35;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Yuzzum (yuzzum), Species, 3 points, Generic.
 * Catalog wording: "You have 3 or more Yuzzum on table."
 * <p>
 * Joh Yowza is a light-side Yuzzum, so he counts for Light and not for Dark.
 * The dark Yuzzum deploys where a bounty hunter is present.
 */
public class Achievement_yuzzum_Tests {
    private static final String ID = "yuzzum";

    private static VirtualTableScenario table() {
        return B35Table.open(
                new HashMap<>() {{
                    put("joh", "7_23"); // Joh Yowza
                    put("seat", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("y1", "6_137"); // Yuzzum
                    put("y2", "6_137"); // Yuzzum
                    put("y3", "6_137"); // Yuzzum
                    put("hunter", "4_91"); // 4-LOM
                    put("other", "2_104"); // Rodian
                }});
    }

    @Test
    public void CatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Yuzzum", row.name());
        assertEquals("You have 3 or more Yuzzum on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TheThirdYuzzumEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("hunter"), scn.GetDSCard("y1"), scn.GetDSCard("y2"));
        awards.AssertNobodyEarned(ID);

        B35Table.darkDeploys(scn, scn.GetDSCard("y3"), site, 10);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void JohOnTheLightSideDoesNotCountForDark() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("hunter"), scn.GetDSCard("y1"), scn.GetDSCard("y2"),
                scn.GetLSCard("joh"));
        awards.AssertNobodyEarned(ID);

        B35Table.darkDeploys(scn, scn.GetDSCard("other"), site, 10);

        awards.AssertNobodyEarned(ID);
    }
}
