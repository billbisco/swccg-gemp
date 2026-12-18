package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Green Squadron (green-squadron), Ships and places, 3 points, Light Side.
 * Catalog wording: "You win a battle at a system or sector in which all your starships are A-wings."
 * Light's A-wing (9_62) and Green Squadron A-wing (9_73) fight a TIE Fighter (1_304) at Kashyyyk.
 * Near miss: the same win with an X-wing (1_146) in place of the Green Squadron A-wing.
 */
public class Achievement_green_squadron_Tests {
    private static final String ID = "green-squadron";

    private VirtualTableScenario ready(String second) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "awing", "9_62", "greenAwing", "9_73", "xwing", "1_146"),
                Map.of("tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("awing"), scn.GetLSCard(second), scn.GetDSCard("tie"));
        return scn;
    }

    @Test
    public void GreenSquadronCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Green Squadron", row.name());
        assertEquals("You win a battle at a system or sector in which all your starships are A-wings.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TwoAwingsWinningAtKashyyykEarnItForLightOnly() {
        var scn = ready("greenAwing");
        var awards = AchievementRecorder.attach(scn);

        // A-wing 3 + Green Squadron A-wing 5 = 8 against the TIE's 1: Dark owes 7.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 7);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnXwingAmongTheWinnersEarnsNothing() {
        var scn = ready("xwing");
        var awards = AchievementRecorder.attach(scn);

        // A-wing 3 + X-wing 3 = 6 against the TIE's 1: Dark owes 5.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 5);

        awards.AssertNobodyEarned(ID);
    }
}
