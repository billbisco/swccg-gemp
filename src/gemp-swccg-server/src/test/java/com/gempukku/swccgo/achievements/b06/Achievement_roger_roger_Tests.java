package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Roger, Roger (roger-roger), People, 3 points, Dark Side.
 * Catalog wording: "You have 4 or more battle droids on table."
 * <p>
 * Three Infantry Battle Droids wait at Tatooine: Marketplace; a fourth battle droid is deployed. Infantry Battle Droid
 * is non-unique, so four copies are a legal board.
 */
public class Achievement_roger_roger_Tests {
    private static final String ID = "roger-roger";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("droid1", "14_80");    // Infantry Battle Droid
                    put("droid2", "14_80");
                    put("droid3", "14_80");
                    put("droid4", "14_80");
                    put("destroyer", "12_104"); // Destroyer Droid: a droid, but no battle droid
                }});
    }

    @Test
    public void RogerRogerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Roger, Roger", row.name());
        assertEquals("You have 4 or more battle droids on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void FourthBattleDroidDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("droid1"), scn.GetDSCard("droid2"), scn.GetDSCard("droid3"));

        B06Table.darkDeploys(scn, scn.GetDSCard("droid4"), site, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeBattleDroidsAndADestroyerDroidDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("droid1"), scn.GetDSCard("droid2"), scn.GetDSCard("droid3"));

        B06Table.darkDeploys(scn, scn.GetDSCard("destroyer"), site, 4);

        awards.AssertNobodyEarned(ID);
    }
}
