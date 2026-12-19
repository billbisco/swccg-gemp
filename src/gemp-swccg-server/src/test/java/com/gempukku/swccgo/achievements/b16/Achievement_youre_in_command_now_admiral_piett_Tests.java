package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * You're In Command Now, Admiral Piett (youre-in-command-now-admiral-piett), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You win a battle in which your Piett pilots Executor."
 * Admiral Piett (9_98) pilots the Executor (4_167) at Tatooine (1_289) and beats Light's X-wing (1_146).
 * Near miss: Admiral Chiraneau (9_97) pilots the Executor instead and wins the same battle.
 */
public class Achievement_youre_in_command_now_admiral_piett_Tests {
    private static final String ID = "youre-in-command-now-admiral-piett";

    private static VirtualTableScenario ready(String pilot) {
        var scn = OrdersHarness.scenario(
                Map.of("xwing", "1_146"),
                Map.of("tatooine", "1_289", "executor", "4_167", "piett", "9_98", "chiraneau", "9_97"));
        scn.StartGame();
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("executor"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("executor"), scn.GetDSCard(pilot));
        return scn;
    }

    @Test
    public void PiettPilotingTheExecutorToVictoryEarnsItForDarkOnly() {
        var scn = ready("piett");
        var awards = AchievementRecorder.attach(scn);

        // Executor 12 + Piett 3 (a Star Destroyer) = 15 against the X-wing's 3: Light owes 12.
        OrdersHarness.darkWinsBattle(scn, scn.GetDSCard("tatooine"), 12);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ChiraneauPilotingTheExecutorEarnsNothing() {
        var scn = ready("chiraneau");
        var awards = AchievementRecorder.attach(scn);

        // Executor 12 + Chiraneau 3 = 15 against the X-wing's 3: Light owes 12.
        OrdersHarness.darkWinsBattle(scn, scn.GetDSCard("tatooine"), 12);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void YoureInCommandNowAdmiralPiettCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("You're In Command Now, Admiral Piett", row.name());
        assertEquals("You win a battle in which your Piett pilots Executor.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
