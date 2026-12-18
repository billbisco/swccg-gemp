package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Bravo Squadron (bravo-squadron), Ships and places, 3 points, Light Side.
 * Catalog wording: "You win a battle at a system in which all your participating starships are N-1 starfighters."
 * Light: Bravo 1 (14_53) piloted by Ric Olie (12_24) and Bravo 2 (14_54) piloted by Officer Dolphe (14_20), against a
 * TIE Fighter (1_304) at Kashyyyk. Near miss: Bravo 1 with Ric wins beside an X-wing (1_146).
 */
public class Achievement_bravo_squadron_Tests {
    private static final String ID = "bravo-squadron";

    private VirtualTableScenario ready(String... ships) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "bravo1", "14_53", "ric", "12_24", "bravo2", "14_54", "dolphe", "14_20", "xwing", "1_146"),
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
    public void BravoSquadronCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bravo Squadron", row.name());
        assertEquals("You win a battle at a system in which all your participating starships are N-1 starfighters.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TwoPilotedN1sWinningEarnItForLightOnly() {
        var scn = ready("bravo1", "bravo2");
        scn.BoardAsPilot(scn.GetLSCard("bravo1"), scn.GetLSCard("ric"));
        scn.BoardAsPilot(scn.GetLSCard("bravo2"), scn.GetLSCard("dolphe"));
        var awards = AchievementRecorder.attach(scn);

        // Bravo 1 with Ric 5 + Bravo 2 with Dolphe 4 = 9 against the TIE's 1: Dark owes 8.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 8);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnN1AndAnXwingWinningEarnNothing() {
        var scn = ready("bravo1", "xwing");
        scn.BoardAsPilot(scn.GetLSCard("bravo1"), scn.GetLSCard("ric"));
        var awards = AchievementRecorder.attach(scn);

        // Bravo 1 with Ric 5 + X-wing 3 = 8 against the TIE's 1: Dark owes 7.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 7);

        awards.AssertNobodyEarned(ID);
    }
}
