package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * All Fighters Follow Me (all-fighters-follow-me), Ships and places, 3 points, Light Side.
 * Catalog wording: "You win a battle at a system or sector in which your starships include 3 or more different snub
 * fighter classes (A-wing, B-wing, X-wing, Y-wing, Z-95); a squadron counts as its class."
 * Light: A-wing (9_62), B-wing Attack Fighter (7_140), X-wing (1_146), Y-wing Assault Squadron (2_74) and Green Squadron
 * A-wing (9_73), against a TIE Fighter (1_304) at Kashyyyk.
 * Near miss: two A-wings and a B-wing: three starships but only two classes.
 */
public class Achievement_all_fighters_follow_me_Tests {
    private static final String ID = "all-fighters-follow-me";

    private VirtualTableScenario ready(String... ships) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "awing", "9_62", "bwing", "7_140", "xwing", "1_146", "ywingSquadron", "2_74", "greenAwing", "9_73"),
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
    public void AllFightersFollowMeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("All Fighters Follow Me", row.name());
        assertEquals("You win a battle at a system or sector in which your starships include 3 or more different snub fighter classes (A-wing, B-wing, X-wing, Y-wing, Z-95); a squadron counts as its class.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void AnAwingBwingAndXwingWinningEarnItForLightOnly() {
        var scn = ready("awing", "bwing", "xwing");
        var awards = AchievementRecorder.attach(scn);

        // A-wing 3 + B-wing 4 + X-wing 3 = 10 against the TIE's 1: Dark owes 9.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 9);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheYwingSquadronCountsAsTheThirdClass() {
        var scn = ready("awing", "xwing", "ywingSquadron");
        var awards = AchievementRecorder.attach(scn);

        // A-wing 3 + X-wing 3 + Y-wing Assault Squadron 6 = 12 against the TIE's 1: Dark owes 11.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 11);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoClassesInThreeStarshipsEarnNothing() {
        var scn = ready("awing", "bwing", "greenAwing");
        var awards = AchievementRecorder.attach(scn);

        // A-wing 3 + B-wing 4 + Green Squadron A-wing 5 = 12 against the TIE's 1: Dark owes 11.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 11);

        awards.AssertNobodyEarned(ID);
    }
}
