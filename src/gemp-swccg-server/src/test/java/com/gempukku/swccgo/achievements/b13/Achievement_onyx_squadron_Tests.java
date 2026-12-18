package com.gempukku.swccgo.achievements.b13;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Onyx Squadron (onyx-squadron), Ships and places, 3 points, Dark Side.
 * Dark's TIE Defender Mark I (7_308) and Onyx 2 (9_161) piloted by Captain Yorr (9_103) beat Light's X-wing (1_146)
 * at Kashyyyk (2_64): all Dark's starships are TIE Defenders. Near miss: a TIE Fighter (1_304) in place of Onyx 2.
 */
public class Achievement_onyx_squadron_Tests {
    private static final String ID = "onyx-squadron";

    private static VirtualTableScenario ready(boolean onyx2) {
        var scn = TieHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146"),
                Map.of("defender", "7_308", "onyx2", "9_161", "yorr", "9_103", "tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"), scn.GetDSCard("defender"));
        if (onyx2) {
            scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("onyx2"));
            scn.BoardAsPilot(scn.GetDSCard("onyx2"), scn.GetDSCard("yorr"));
        }
        else
            scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("tie"));
        return scn;
    }

    @Test
    public void OnyxSquadronCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Onyx Squadron", row.name());
        assertEquals("You win a battle at a system or sector in which all your starships are TIE Defenders.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
    @Test
    public void TwoTieDefendersWinningAtKashyyykEarnItForDarkOnly() {
        var scn = ready(true);
        var awards = AchievementRecorder.attach(scn);

        // TIE Defender Mark I 3 + Onyx 2 3 (+3 Yorr piloting a starfighter) = 9 against the X-wing's 3: Light owes 6.
        TieHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ATieFighterAmongTheWinnersEarnsNothing() {
        var scn = ready(false);
        var awards = AchievementRecorder.attach(scn);

        // TIE Defender Mark I 3 + TIE Fighter 1 = 4 against the X-wing's 3: Light owes 1.
        TieHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 1);

        awards.AssertNobodyEarned(ID);
    }
}
