package com.gempukku.swccgo.achievements.b15;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Close Up Formation (close-up-formation), Ships and places, 3 points, Generic.
 * Catalog wording: "You win a battle at a system or sector in which 6 or more of your starships participate."
 * Light: six Corellian Corvettes (1_140, power 5, permanent pilot) win a battle at Kashyyyk (2_64) against a TIE Fighter
 * (1_304, power 1). Dark: six TIE Fighters win against an X-wing (1_146, power 3). Nobody draws battle destiny.
 * Near miss: five Corvettes win the same battle.
 */
public class Achievement_close_up_formation_Tests {
    private static final String ID = "close-up-formation";

    /** Kashyyyk with {@code corvettes} Light Corvettes and one Dark TIE Fighter. */
    private static VirtualTableScenario corvettes(int corvettes) {
        var scn = B15Harness.scenario(
                Map.of("kashyyyk", "2_64", "c1", "1_140", "c2", "1_140", "c3", "1_140", "c4", "1_140", "c5", "1_140", "c6", "1_140"),
                Map.of("tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("tie"));
        for (int i = 1; i <= corvettes; i++)
            scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("c" + i));
        return scn;
    }

    @Test
    public void SixCorvettesWinningEarnItForLightOnly() {
        var scn = corvettes(6);
        var awards = AchievementRecorder.attach(scn);

        // 6 x 5 = 30 against 1: Dark owes 29.
        B15Harness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 29);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SixTieFightersWinningEarnItForDarkOnly() {
        var scn = B15Harness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146"),
                Map.of("t1", "1_304", "t2", "1_304", "t3", "1_304", "t4", "1_304", "t5", "1_304", "t6", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"), scn.GetDSCard("t1"), scn.GetDSCard("t2"), scn.GetDSCard("t3"),
                scn.GetDSCard("t4"), scn.GetDSCard("t5"), scn.GetDSCard("t6"));
        var awards = AchievementRecorder.attach(scn);

        // 6 x 1 = 6 against 3: Light owes 3.
        B15Harness.darkWinsBattle(scn, kashyyyk, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FiveCorvettesEarnNothing() {
        var scn = corvettes(5);
        var awards = AchievementRecorder.attach(scn);

        // 5 x 5 = 25 against 1: Dark owes 24.
        B15Harness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 24);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void CloseUpFormationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Close Up Formation", row.name());
        assertEquals("You win a battle at a system or sector in which 6 or more of your starships participate.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Generic", row.side());
    }
}
