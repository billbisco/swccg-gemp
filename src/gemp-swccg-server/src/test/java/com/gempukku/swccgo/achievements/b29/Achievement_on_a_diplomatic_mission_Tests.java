package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * On A Diplomatic Mission (on-a-diplomatic-mission), Ships and places, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Corellian corvettes on table, one of them Tantive IV."
 * Light has Tantive IV (2_73) and a Corellian Corvette (1_140) at Kashyyyk (2_64) and deploys a second Corellian Corvette there.
 * Near miss: three Corellian Corvettes without Tantive IV.
 */
public class Achievement_on_a_diplomatic_mission_Tests {
    private static final String ID = "on-a-diplomatic-mission";

    private static VirtualTableScenario ready() {
        var scn = B29Harness.scenario(
                Map.of("kashyyyk", "2_64", "tantive", "2_73", "corvette1", "1_140", "corvette2", "1_140", "corvette3", "1_140"),
                Map.of());
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        return scn;
    }

    @Test
    public void ThreeCorvettesWithTantiveIVEarnItForLightOnly() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("tantive"), scn.GetLSCard("corvette1"));
        var awards = AchievementRecorder.attach(scn);

        B29Harness.lightDeploys(scn, scn.GetLSCard("corvette2"), kashyyyk, 10);

        assertEquals(kashyyyk, scn.GetLSCard("corvette2").getAtLocation());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThreeCorvettesWithoutTantiveIVEarnNothing() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("corvette1"), scn.GetLSCard("corvette2"));
        var awards = AchievementRecorder.attach(scn);

        B29Harness.lightDeploys(scn, scn.GetLSCard("corvette3"), kashyyyk, 10);

        assertEquals(kashyyyk, scn.GetLSCard("corvette3").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OnADiplomaticMissionCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("On A Diplomatic Mission", row.name());
        assertEquals("You have 3 or more Corellian corvettes on table, one of them Tantive IV.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
