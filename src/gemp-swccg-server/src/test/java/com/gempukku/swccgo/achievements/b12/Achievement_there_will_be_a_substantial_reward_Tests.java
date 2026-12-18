package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * There Will Be A Substantial Reward (there-will-be-a-substantial-reward), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You win a battle at a system or sector in which 2 or more of your bounty hunter starships participate
 * (Slave I, Hound's Tooth, IG-2000, Mist Hunter, Punishing One, any version)."
 * Dark: Boba Fett In Slave I (109_8) and Zuckuss In Mist Hunter (110_12) against an X-wing (1_146) at Kashyyyk.
 * Near miss: Boba Fett In Slave I wins beside a TIE Fighter (1_304) instead.
 */
public class Achievement_there_will_be_a_substantial_reward_Tests {
    private static final String ID = "there-will-be-a-substantial-reward";

    private VirtualTableScenario ready(String second) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146"),
                Map.of("slave1", "109_8", "mistHunter", "110_12", "tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("slave1"), scn.GetDSCard(second), scn.GetLSCard("xwing"));
        return scn;
    }

    @Test
    public void SubstantialRewardCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("There Will Be A Substantial Reward", row.name());
        assertEquals("You win a battle at a system or sector in which 2 or more of your bounty hunter starships participate (Slave I, Hound's Tooth, IG-2000, Mist Hunter, Punishing One, any version).", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SlaveOneAndMistHunterWinningEarnItForDarkOnly() {
        var scn = ready("mistHunter");
        var awards = AchievementRecorder.attach(scn);

        // Boba Fett In Slave I 7 + Zuckuss In Mist Hunter 4 = 11 against the X-wing's 3: Light owes 8.
        SpaceBattleHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 8);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SlaveOneAndATieWinningEarnNothing() {
        var scn = ready("tie");
        var awards = AchievementRecorder.attach(scn);

        // Boba Fett In Slave I 7 + TIE Fighter 1 = 8 against the X-wing's 3: Light owes 5.
        SpaceBattleHarness.darkWinsBattle(scn, scn.GetLSCard("kashyyyk"), 5);

        awards.AssertNobodyEarned(ID);
    }
}
