package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Ackbar's Command (ackbars-command), Ships and places, 3 points, Light Side.
 * Catalog wording: "You win a battle in which your Admiral Ackbar pilots Home One."
 * Admiral Ackbar (9_6) pilots Home One (9_74) at Kashyyyk (2_64) and beats Dark's TIE Fighter (1_304).
 * Near miss: Ackbar pilots a Mon Calamari Star Cruiser (9_79) instead and wins the same battle.
 */
public class Achievement_ackbars_command_Tests {
    private static final String ID = "ackbars-command";

    private static VirtualTableScenario ready(String ship) {
        var scn = OrdersHarness.scenario(
                Map.of("kashyyyk", "2_64", "homeOne", "9_74", "cruiser", "9_79", "ackbar", "9_6"),
                Map.of("tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard(ship), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("ackbar"));
        return scn;
    }

    @Test
    public void AckbarPilotingHomeOneToVictoryEarnsItForLightOnly() {
        var scn = ready("homeOne");
        var awards = AchievementRecorder.attach(scn);

        // Home One 9 + Ackbar 3 = 12 against the TIE's 1: Dark owes 11.
        OrdersHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 11);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AckbarPilotingAStarCruiserEarnsNothing() {
        var scn = ready("cruiser");
        var awards = AchievementRecorder.attach(scn);

        // Mon Calamari Star Cruiser 7 + Ackbar 3 = 10 against the TIE's 1: Dark owes 9.
        OrdersHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 9);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AckbarsCommandCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Ackbar's Command", row.name());
        assertEquals("You win a battle in which your Admiral Ackbar pilots Home One.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
