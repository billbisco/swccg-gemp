package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Red Five Standing By (red-five-standing-by), Ships and places, 3 points, Light Side.
 * Catalog wording: "You win a battle in which your Luke pilots Red 5 with R2-D2 aboard (Artoo-Detoo In Red 5 counts)."
 * Light: Luke Skywalker (1_19) pilots Red 5 (2_71) with R2-D2 (2_14) aboard, or pilots Artoo-Detoo In Red 5 (111_2),
 * against a TIE Fighter (1_304) at Kashyyyk. Near miss: Luke pilots Red 5 without R2-D2.
 */
public class Achievement_red_five_standing_by_Tests {
    private static final String ID = "red-five-standing-by";

    private VirtualTableScenario ready(String red5) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "red5", "2_71", "artooRed5", "111_2", "luke", "1_19", "r2", "2_14"),
                Map.of("tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard(red5), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard(red5), scn.GetLSCard("luke"));
        return scn;
    }

    @Test
    public void RedFiveStandingByCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Red Five Standing By", row.name());
        assertEquals("You win a battle in which your Luke pilots Red 5 with R2-D2 aboard (Artoo-Detoo In Red 5 counts).", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void LukeInRedFiveWithArtooWinningEarnsItForLightOnly() {
        var scn = ready("red5");
        scn.BoardAsPassenger(scn.GetLSCard("red5"), scn.GetLSCard("r2"));
        var awards = AchievementRecorder.attach(scn);

        // Red 5 with Luke and R2-D2 9 against the TIE's 1: Dark owes 8.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 8);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LukeInArtooDetooInRedFiveWinningEarnsIt() {
        var scn = ready("artooRed5");
        var awards = AchievementRecorder.attach(scn);

        // Artoo-Detoo In Red 5 with Luke 8 against the TIE's 1: Dark owes 7.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 7);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LukeInRedFiveWithoutArtooEarnsNothing() {
        var scn = ready("red5");
        var awards = AchievementRecorder.attach(scn);

        // Red 5 with Luke 6 against the TIE's 1: Dark owes 5.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 5);

        awards.AssertNobodyEarned(ID);
    }
}
