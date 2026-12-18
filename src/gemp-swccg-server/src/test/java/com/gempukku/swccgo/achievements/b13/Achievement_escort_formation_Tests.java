package com.gempukku.swccgo.achievements.b13;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Escort Formation (escort-formation), Ships and places, 1 point, Dark Side.
 * Dark's TIE Fighter (1_304), TIE Advanced x1 (1_303) and TIE Interceptor (9_175) beat Light's X-wing (1_146) at
 * Kashyyyk (2_64): three TIE models. Squadrons count by their models: Death Star Assault Squadron (7_303, a TIE Advanced
 * x1 and two TIE/lns) with a TIE Interceptor is three models too. Near miss: two TIE Fighters and a TIE Advanced x1 (two models).
 */
public class Achievement_escort_formation_Tests {
    private static final String ID = "escort-formation";

    private static VirtualTableScenario ready(String... ties) {
        var scn = TieHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146"),
                Map.of("tie", "1_304", "tie2", "1_304", "x1", "1_303", "interceptor", "9_175", "dsas", "7_303"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"));
        for (String tie : ties)
            scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard(tie));
        return scn;
    }

    @Test
    public void EscortFormationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Escort Formation", row.name());
        assertEquals("You win a battle at a system or sector in which your starships include 3 or more different TIE models; squadrons count.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
    @Test
    public void ThreeTieModelsWinningAtKashyyykEarnItForDarkOnly() {
        var scn = ready("tie", "x1", "interceptor");
        var awards = AchievementRecorder.attach(scn);

        // TIE Fighter 1 + TIE Advanced x1 2 + TIE Interceptor 3 (+1 present with an X-wing) = 7 against the X-wing's 3: Light owes 4.
        TieHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeathStarAssaultSquadronCountsAsItsModels() {
        var scn = ready("dsas", "interceptor");
        var awards = AchievementRecorder.attach(scn);

        // Death Star Assault Squadron 3 (+9: its pilots add 9 to Vader's Custom TIE, which it is) + TIE Interceptor 4 = 16
        // against the X-wing's 3: Light owes 13.
        TieHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 13);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoTieModelsEarnNothing() {
        var scn = ready("tie", "tie2", "x1");
        var awards = AchievementRecorder.attach(scn);

        // TIE Fighter 1 + TIE Fighter 1 + TIE Advanced x1 2 = 4 against the X-wing's 3: Light owes 1.
        TieHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 1);

        awards.AssertNobodyEarned(ID);
    }
}
