package com.gempukku.swccgo.achievements.game;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * She'll Hold Together (shell-hold-together), Game group, 5 points.
 * Catalog wording: "You win the game by depleting an opponent's Life Force while you have only 1 Life Force."
 * <p>
 * Life Force is Reserve Deck + Force Pile + Used Pile, exactly 1. Only a win by depleting the loser's Life Force counts, not a concession or a timeout.
 */
public class Achievement_shell_hold_together_Tests {
    private static final String ID = "shell-hold-together";
    private static final String MIRROR = "that-is-why-you-fail";

    @Test
    public void ShellHoldTogetherCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("She'll Hold Together", row.name());
        assertEquals("You win the game by depleting an opponent's Life Force while you have only 1 Life Force.", row.description());
        assertEquals(5, row.points());
        assertEquals("Game", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void WinningAtOneLifeForceEarnsItAndTheMirrorForTheLoser() {
        VirtualTableScenario scn = OneLifeHarness.start();
        var awards = AchievementRecorder.attach(scn);
        OneLifeHarness.leave(scn, scn.DS, 1);
        OneLifeHarness.leave(scn, scn.LS, 0);

        scn.game().checkLifeForceDepleted();

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, MIRROR);
        awards.AssertNotEarned(scn.DS, MIRROR);
    }

    @Test
    public void WinningAtTwoLifeForceEarnsNothing() {
        VirtualTableScenario scn = OneLifeHarness.start();
        var awards = AchievementRecorder.attach(scn);
        OneLifeHarness.leave(scn, scn.DS, 2);
        OneLifeHarness.leave(scn, scn.LS, 0);

        scn.game().checkLifeForceDepleted();

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
    }

    @Test
    public void AConcessionWinAtOneLifeForceEarnsNothing() {
        VirtualTableScenario scn = OneLifeHarness.start();
        var awards = AchievementRecorder.attach(scn);
        OneLifeHarness.leave(scn, scn.DS, 1);
        assertEquals(1, OneLifeHarness.lifeForce(scn, scn.DS));

        scn.game().playerLost(scn.LS, GameEndReason.LOSS__CONCEDED);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
    }

    @Test
    public void ATimeoutWinAtOneLifeForceEarnsNothing() {
        VirtualTableScenario scn = OneLifeHarness.start();
        var awards = AchievementRecorder.attach(scn);
        OneLifeHarness.leave(scn, scn.DS, 1);
        assertEquals(1, OneLifeHarness.lifeForce(scn, scn.DS));

        scn.game().playerLost(scn.LS, GameEndReason.LOSS__GAME_TIMEOUT);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
    }
}
