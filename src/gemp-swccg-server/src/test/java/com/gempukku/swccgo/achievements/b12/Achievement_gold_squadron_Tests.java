package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Gold Squadron (gold-squadron), Ships and places, 3 points, Light Side.
 * Catalog wording: "You win a battle at a system or sector in which all your starships are Y-wings (Y-wing Assault Squadron counts)."
 * Light's Y-wing (1_147) and Y-wing Assault Squadron (2_74) beat a TIE Fighter (1_304) at Kashyyyk.
 * Near miss: a Y-wing and an X-wing (1_146) win the same battle.
 */
public class Achievement_gold_squadron_Tests {
    private static final String ID = "gold-squadron";

    private VirtualTableScenario ready(String... ships) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "ywing", "1_147", "ywingSquadron", "2_74", "xwing", "1_146"),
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
    public void GoldSquadronCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Gold Squadron", row.name());
        assertEquals("You win a battle at a system or sector in which all your starships are Y-wings (Y-wing Assault Squadron counts).", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void AYwingAndTheYwingSquadronWinningEarnItForLightOnly() {
        var scn = ready("ywing", "ywingSquadron");
        var awards = AchievementRecorder.attach(scn);

        // Y-wing 2 + Y-wing Assault Squadron 6 = 8 against the TIE's 1: Dark owes 7.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 7);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AYwingAndAnXwingWinningEarnNothing() {
        var scn = ready("ywing", "xwing");
        var awards = AchievementRecorder.attach(scn);

        // Y-wing 2 + X-wing 3 = 5 against the TIE's 1: Dark owes 4.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 4);

        awards.AssertNobodyEarned(ID);
    }
}
