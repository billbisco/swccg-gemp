package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Headhunters (headhunters), Ships and places, 3 points, Light Side.
 * Catalog wording: "You win a battle at a system or sector in which all your starships are Z-95s."
 * Light's Z-95 Headhunter (106_9) and Tala 1 (9_84, a modified Z-95, piloted by Colonel Cracken 9_8) beat a TIE Fighter
 * (1_304) at Kashyyyk. Near miss: the Z-95 and an X-wing (1_146) win the same battle.
 */
public class Achievement_headhunters_Tests {
    private static final String ID = "headhunters";

    private VirtualTableScenario ready(String... ships) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "z95", "106_9", "tala1", "9_84", "cracken", "9_8", "xwing", "1_146"),
                Map.of("tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        for (String ship : ships)
            scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard(ship));
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("tie"));
        return scn;
    }

    @Test
    public void HeadhuntersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Headhunters", row.name());
        assertEquals("You win a battle at a system or sector in which all your starships are Z-95s.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TwoZ95sWinningEarnItForLightOnly() {
        var scn = ready("z95", "tala1");
        scn.BoardAsPilot(scn.GetLSCard("tala1"), scn.GetLSCard("cracken"));
        var awards = AchievementRecorder.attach(scn);

        // Z-95 Headhunter 2 + Tala 1 with Cracken 4 = 6 against the TIE's 1: Dark owes 5.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 5);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AZ95AndAnXwingWinningEarnNothing() {
        var scn = ready("z95", "xwing");
        var awards = AchievementRecorder.attach(scn);

        // Z-95 Headhunter 2 + X-wing 3 = 5 against the TIE's 1: Dark owes 4.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 4);

        awards.AssertNobodyEarned(ID);
    }
}
