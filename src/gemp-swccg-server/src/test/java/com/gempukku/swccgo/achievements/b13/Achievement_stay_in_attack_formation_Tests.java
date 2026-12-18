package com.gempukku.swccgo.achievements.b13;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Stay In Attack Formation (stay-in-attack-formation), Ships and places, 3 points, Dark Side.
 * Dark's Vader's Custom TIE (1_306) piloted by Darth Vader (1_168) beats Light's X-wing (1_146) at Kashyyyk (2_64).
 * Death Star Assault Squadron (7_303) carries the Vader's Custom TIE persona with Vader as a permanent pilot, so its win
 * counts too. Near miss: Vader's Custom TIE piloted by DS-181-4 (9_108) instead of Vader.
 */
public class Achievement_stay_in_attack_formation_Tests {
    private static final String ID = "stay-in-attack-formation";

    private static VirtualTableScenario ready() {
        var scn = TieHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146"),
                Map.of("custom", "1_306", "vader", "1_168", "ds1814", "9_108", "dsas", "7_303"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"));
        return scn;
    }

    private static VirtualTableScenario customTiePilotedBy(String pilot) {
        var scn = ready();
        scn.MoveCardsToLocation(scn.GetLSCard("kashyyyk"), scn.GetDSCard("custom"));
        scn.BoardAsPilot(scn.GetDSCard("custom"), scn.GetDSCard(pilot));
        return scn;
    }

    @Test
    public void StayInAttackFormationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Stay In Attack Formation", row.name());
        assertEquals("You win a battle in which your Vader (any version) pilots Vader's Custom TIE (any version); your Death Star Assault Squadron also counts.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
    @Test
    public void VaderPilotingHisCustomTieToVictoryEarnsItForDarkOnly() {
        var scn = customTiePilotedBy("vader");
        var awards = AchievementRecorder.attach(scn);

        // Vader's Custom TIE 2 (+4 Vader piloting it) = 6 against the X-wing's 3: Light owes 3.
        TieHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeathStarAssaultSquadronWinningEarnsItForDarkOnly() {
        var scn = ready();
        scn.MoveCardsToLocation(scn.GetLSCard("kashyyyk"), scn.GetDSCard("dsas"));
        var awards = AchievementRecorder.attach(scn);

        // Death Star Assault Squadron 3 (+9 its permanent pilots) = 12 against the X-wing's 3: Light owes 9.
        TieHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 9);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AnotherPilotInVadersCustomTieEarnsNothing() {
        var scn = customTiePilotedBy("ds1814");
        var awards = AchievementRecorder.attach(scn);

        // Vader's Custom TIE 2 (+3 DS-181-4 piloting a TIE) = 5 against the X-wing's 3: Light owes 2.
        TieHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 2);

        awards.AssertNobodyEarned(ID);
    }
}
