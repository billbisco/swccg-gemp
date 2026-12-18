package com.gempukku.swccgo.achievements.b13;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Onyx Leader (onyx-leader), Ships and places, 3 points, Dark Side.
 * Dark's Onyx 1 (9_160) piloted by Colonel Jendon (9_105) and Onyx 2 (9_161) piloted by Captain Yorr (9_103) battle
 * Light's X-wing (1_146) at Kashyyyk (2_64): Yorr and Jendon are in a battle together.
 * Near miss: Onyx 2 with Yorr waits at Tatooine (1_289), so Jendon battles without him.
 */
public class Achievement_onyx_leader_Tests {
    private static final String ID = "onyx-leader";

    private static VirtualTableScenario ready(boolean together) {
        var scn = TieHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146"),
                Map.of("onyx1", "9_160", "jendon", "9_105", "onyx2", "9_161", "yorr", "9_103", "tatooine", "1_289"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"), scn.GetDSCard("onyx1"));
        scn.MoveCardsToLocation(together ? kashyyyk : tatooine, scn.GetDSCard("onyx2"));
        scn.BoardAsPilot(scn.GetDSCard("onyx1"), scn.GetDSCard("jendon"));
        scn.BoardAsPilot(scn.GetDSCard("onyx2"), scn.GetDSCard("yorr"));
        return scn;
    }

    @Test
    public void OnyxLeaderCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Onyx Leader", row.name());
        assertEquals("Your Captain Yorr and your Colonel Jendon are in a battle together.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
    @Test
    public void YorrAndJendonBattlingTogetherEarnItForDarkOnly() {
        var scn = ready(true);
        var awards = AchievementRecorder.attach(scn);

        // Onyx 1 3 (+3 Jendon) + Onyx 2 3 (+3 Yorr) = 12 against the X-wing's 3: Light owes 9.
        TieHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 9);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void JendonBattlingWithoutYorrEarnsNothing() {
        var scn = ready(false);
        var awards = AchievementRecorder.attach(scn);

        // Onyx 1 3 (+3 Jendon) = 6 against the X-wing's 3: Light owes 3.
        TieHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 3);

        awards.AssertNobodyEarned(ID);
    }
}
