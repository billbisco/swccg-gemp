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
 * Joh Yowza is a Yuzzum on the light side. He counts for the player who has him.
 * The dark Yuzzum deploys to a site where a bounty hunter is present.
 */
public class Achievement_yuzzum_Tests {
    private static final String ID = "yuzzum";

    private static VirtualTableScenario table() {
        return B35Table.open(
                new HashMap<>() {{
                    put("joh", "7_23"); // Joh Yowza
                    put("ly1", "6_137"); // Yuzzum, held by Light for the Joh count
                    put("ly2", "6_137"); // Yuzzum
                    put("lother", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("y1", "6_137"); // Yuzzum
                    put("y2", "6_137"); // Yuzzum
                    put("y3", "6_137"); // Yuzzum
                    put("hunter", "4_91"); // 4-LOM, bounty hunter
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
    public void JohOnTheOtherSideDoesNotCountForDark() {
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

    @Test
    public void JohAsTheThirdYuzzumEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("ly1"), scn.GetLSCard("ly2"));
        awards.AssertNobodyEarned(ID);

        // Joh Yowza is a light-side Yuzzum. The other two are the dark-side printing, owned by Light here.
        B35Table.lightDeploys(scn, scn.GetLSCard("joh"), site, 10);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
