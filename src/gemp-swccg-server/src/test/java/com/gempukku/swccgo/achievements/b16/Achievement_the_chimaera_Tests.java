package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * The Chimaera (the-chimaera), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You win a battle in which your Grand Admiral Thrawn pilots a Star Destroyer."
 * Grand Admiral Thrawn (10_40) pilots the Chimaera (9_154) at Tatooine (1_289) and beats Light's X-wing (1_146). Both
 * players pass on drawing battle destiny, so power alone decides it.
 * Near miss: Admiral Chiraneau (9_97) pilots the Chimaera instead and wins the same battle.
 */
public class Achievement_the_chimaera_Tests {
    private static final String ID = "the-chimaera";

    private static VirtualTableScenario ready(String pilot) {
        var scn = OrdersHarness.scenario(
                Map.of("xwing", "1_146"),
                Map.of("tatooine", "1_289", "chimaera", "9_154", "thrawn", "10_40", "chiraneau", "9_97"));
        scn.StartGame();
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("chimaera"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("chimaera"), scn.GetDSCard(pilot));
        return scn;
    }

    @Test
    public void ThrawnPilotingTheChimaeraToVictoryEarnsItForDarkOnly() {
        var scn = ready("thrawn");
        var awards = AchievementRecorder.attach(scn);

        // Chimaera 8 + Thrawn 3 = 11 against the X-wing's 3: Light owes 8.
        OrdersHarness.darkWinsBattle(scn, scn.GetDSCard("tatooine"), 8);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ChiraneauPilotingTheChimaeraEarnsNothing() {
        var scn = ready("chiraneau");
        var awards = AchievementRecorder.attach(scn);

        // Chimaera 8 + Chiraneau 3 = 11 against the X-wing's 3: Light owes 8.
        OrdersHarness.darkWinsBattle(scn, scn.GetDSCard("tatooine"), 8);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TheChimaeraCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Chimaera", row.name());
        assertEquals("You win a battle in which your Grand Admiral Thrawn pilots a Star Destroyer.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
