package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Two Of Them, Coming Right At Us (two-of-them-coming-right-at-us), Ships and places, 3 points, Generic.
 * Catalog wording: "Your lone starship wins a battle against 2 or more of an opponent's starships."
 * Light: a Green Squadron A-wing (9_73) alone against a TIE Fighter (1_304) and a TIE Advanced x1 (1_303) at Kashyyyk.
 * Dark: Boba Fett In Slave I (109_8) alone against an X-wing (1_146) and a Y-wing (1_147).
 * Near miss: the A-wing alone against the TIE Fighter only.
 */
public class Achievement_two_of_them_coming_right_at_us_Tests {
    private static final String ID = "two-of-them-coming-right-at-us";

    private VirtualTableScenario ready() {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "greenAwing", "9_73", "xwing", "1_146", "ywing", "1_147"),
                Map.of("tie", "1_304", "tieAdvanced", "1_303", "slave1", "109_8"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        return scn;
    }

    @Test
    public void TwoOfThemCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Two Of Them, Coming Right At Us", row.name());
        assertEquals("Your lone starship wins a battle against 2 or more of an opponent's starships.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ALoneAwingBeatingTwoTiesEarnsItForLightOnly() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("greenAwing"), scn.GetDSCard("tie"), scn.GetDSCard("tieAdvanced"));
        var awards = AchievementRecorder.attach(scn);

        // Green Squadron A-wing 5 against the TIE Fighter's 1 + the TIE Advanced's 2 = 3: Dark owes 2.
        SpaceBattleHarness.lightWinsBattle(scn, kashyyyk, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ALoneAwingBeatingOneTieEarnsNothing() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("greenAwing"), scn.GetDSCard("tie"));
        var awards = AchievementRecorder.attach(scn);

        // Green Squadron A-wing 5 against the TIE Fighter's 1: Dark owes 4.
        SpaceBattleHarness.lightWinsBattle(scn, kashyyyk, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void SlaveOneAloneBeatingAnXwingAndAYwingEarnsItForDarkOnly() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("slave1"), scn.GetLSCard("xwing"), scn.GetLSCard("ywing"));
        var awards = AchievementRecorder.attach(scn);

        // Boba Fett In Slave I 7 against the X-wing's 3 + the Y-wing's 2 = 5: Light owes 2.
        SpaceBattleHarness.darkWinsBattle(scn, kashyyyk, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
