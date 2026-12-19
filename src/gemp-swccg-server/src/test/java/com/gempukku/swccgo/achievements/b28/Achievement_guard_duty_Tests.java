package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Guard Duty (guard-duty), People, 3 points, Generic.
 * Catalog wording: "You have 3 or more Rebel Guards or Imperial Trooper Guards on table."
 * <p>
 * Rebel Guard and Imperial Trooper Guard (Premiere): "Power +4 when defending a battle. Cannot move." Two wait on table
 * and the third is deployed. Rebel Squad Leader carries the guard keyword but is not a Rebel Guard.
 */
public class Achievement_guard_duty_Tests {
    private static final String ID = "guard-duty";

    private static VirtualTableScenario table() {
        return B28Table.open(
                new HashMap<>() {{
                    put("guard1", "1_26");      // Rebel Guard
                    put("guard2", "1_26");
                    put("guard3", "1_26");
                    put("leader", "2_18");      // Rebel Squad Leader: keyword guard, not a Rebel Guard
                }},
                new HashMap<>() {{
                    put("itg1", "1_181");       // Imperial Trooper Guard
                    put("itg2", "1_181");
                    put("itg3", "1_181");
                }});
    }

    @Test
    public void GuardDutyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Guard Duty", row.name());
        assertEquals("You have 3 or more Rebel Guards or Imperial Trooper Guards on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThirdImperialTrooperGuardEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("itg1"), scn.GetDSCard("itg2"));

        B28Table.darkDeploys(scn, scn.GetDSCard("itg3"), marketplace, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThirdRebelGuardEarnsItForLightOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("guard1"), scn.GetLSCard("guard2"));

        B28Table.lightDeploys(scn, scn.GetLSCard("guard3"), walkway, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoRebelGuardsAndARebelSquadLeaderDoNotEarnIt() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("guard1"), scn.GetLSCard("guard2"));

        B28Table.lightDeploys(scn, scn.GetLSCard("leader"), walkway, 4);

        awards.AssertNobodyEarned(ID);
    }
}
