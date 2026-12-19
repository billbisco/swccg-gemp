package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Lord Vader's Shuttle (lord-vaders-shuttle), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You win a battle at a system in which your Vader is aboard Vader's Personal Shuttle."
 * Dark: Vader's Personal Shuttle (7_309) with Darth Vader (1_168) aboard, escorted by a TIE Fighter
 * (1_304) and a TIE Advanced x1 (1_303), against an X-wing (1_146) at Kashyyyk.
 * Near miss: Emperor Palpatine (9_109) rides the shuttle instead of Vader.
 */
public class Achievement_lord_vaders_shuttle_Tests {
    private static final String ID = "lord-vaders-shuttle";

    private VirtualTableScenario ready(String passenger) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146"),
                Map.of("shuttle", "7_309", "emperor", "9_109", "vader", "1_168",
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
    public void LordVadersShuttleCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Lord Vader's Shuttle", row.name());
        assertEquals("You win a battle at a system in which your Vader is aboard Vader's Personal Shuttle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TheShuttleWithVaderAboardWinningEarnsItForDarkOnly() {
        var scn = ready("vader");
        var awards = AchievementRecorder.attach(scn);

        // Vader's Personal Shuttle 2 + TIE Advanced 2 + TIE Fighter 1 = 5 against the X-wing's 3: Light owes 2.
        SpaceBattleHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheShuttleWithTheEmperorAboardEarnsNothing() {
        var scn = ready("emperor");
        var awards = AchievementRecorder.attach(scn);

        // Vader's Personal Shuttle 2 + TIE Advanced 2 + TIE Fighter 1 = 5 against the X-wing's 3: Light owes 2.
        SpaceBattleHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 2);

        awards.AssertNobodyEarned(ID);
    }
}
