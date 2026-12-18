package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Blue Squadron (blue-squadron), Ships and places, 3 points, Light Side.
 * Catalog wording: "You win a battle at a system or sector in which all your starships are B-wings (B-wing Attack Squadron counts)."
 * Light's B-wing Attack Fighter (7_140) and B-wing Attack Squadron (9_65) beat a TIE Fighter (1_304) at Kashyyyk.
 * Near miss: a B-wing and an X-wing (1_146) win the same battle.
 */
public class Achievement_blue_squadron_Tests {
    private static final String ID = "blue-squadron";

    private VirtualTableScenario ready(String... ships) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "bwing", "7_140", "bwingSquadron", "9_65", "xwing", "1_146"),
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
    public void BlueSquadronCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Blue Squadron", row.name());
        assertEquals("You win a battle at a system or sector in which all your starships are B-wings (B-wing Attack Squadron counts).", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ABwingAndTheBwingSquadronWinningEarnItForLightOnly() {
        var scn = ready("bwing", "bwingSquadron");
        var awards = AchievementRecorder.attach(scn);

        // B-wing 4 + B-wing Attack Squadron 12 = 16 against the TIE's 1: Dark owes 15.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 15);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ABwingAndAnXwingWinningEarnNothing() {
        var scn = ready("bwing", "xwing");
        var awards = AchievementRecorder.attach(scn);

        // B-wing 4 + X-wing 3 = 7 against the TIE's 1: Dark owes 6.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 6);

        awards.AssertNobodyEarned(ID);
    }
}
