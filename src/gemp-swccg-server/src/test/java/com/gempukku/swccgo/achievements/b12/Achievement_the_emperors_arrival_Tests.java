package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * The Emperor's Arrival (the-emperors-arrival), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You win a battle at a system in which your Emperor is aboard the Emperor's Personal Shuttle."
 * Dark: Emperor's Personal Shuttle (9_156) with Emperor Palpatine (9_109) aboard, escorted by a TIE Fighter
 * (1_304) and a TIE Advanced x1 (1_303), against an X-wing (1_146) at Kashyyyk.
 * Near miss: Darth Vader (1_168) rides the shuttle instead of the Emperor.
 */
public class Achievement_the_emperors_arrival_Tests {
    private static final String ID = "the-emperors-arrival";

    private VirtualTableScenario ready(String passenger) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146"),
                Map.of("shuttle", "9_156", "emperor", "9_109", "vader", "1_168",
                        "tie", "1_304", "tieAdvanced", "1_303"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("shuttle"), scn.GetDSCard("tie"), scn.GetDSCard("tieAdvanced"),
                scn.GetLSCard("xwing"));
        scn.BoardAsPassenger(scn.GetDSCard("shuttle"), scn.GetDSCard(passenger));
        return scn;
    }

    @Test
    public void TheEmperorsArrivalCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Emperor's Arrival", row.name());
        assertEquals("You win a battle at a system in which your Emperor is aboard the Emperor's Personal Shuttle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TheShuttleWithTheEmperorAboardWinningEarnsItForDarkOnly() {
        var scn = ready("emperor");
        var awards = AchievementRecorder.attach(scn);

        // Emperor's Personal Shuttle 2 + TIE Advanced 2 + TIE Fighter 1 = 5 against the X-wing's 3: Light owes 2.
        SpaceBattleHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheShuttleWithVaderAboardEarnsNothing() {
        var scn = ready("vader");
        var awards = AchievementRecorder.attach(scn);

        // Emperor's Personal Shuttle 2 + TIE Advanced 2 + TIE Fighter 1 = 5 against the X-wing's 3: Light owes 2.
        SpaceBattleHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 2);

        awards.AssertNobodyEarned(ID);
    }
}
