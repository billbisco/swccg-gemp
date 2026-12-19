package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Black Sun Rising (black-sun-rising), Plays, 3 points, Dark Side.
 * Catalog wording: "Your [Independent] starship makes a regular move during your control phase through Black Sun Fleet,
 * then wins a battle that turn."
 * Black Sun Fleet (10_32) on table. In Dark's control phase it moves the Stinger (10_49, an [Independent] starfighter with
 * a permanent pilot, power 3) from Kessel (1_288) to Tatooine (1_289); in the battle phase the Stinger beats Light's Naboo
 * Defense Fighter (12_90, power 2) there.
 * Near miss: the same Black Sun Fleet move, but the Stinger battles and wins at Tatooine only on Dark's next turn.
 * Hook: Black Sun Fleet reports the card fact black-sun-fleet-move once the starship has moved.
 */
public class Achievement_black_sun_rising_Tests {
    private static final String ID = "black-sun-rising";

    private static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of("fighter", "12_90"),
                Map.of("kessel", "1_288", "tatooine", "1_289", "stinger", "10_49", "fleet", "10_32"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("stinger"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("fighter"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("fleet"));
        return scn;
    }

    /** In its battle phase, Dark battles at Tatooine the same turn: Stinger 3 against the Naboo Defense Fighter's 2, Light owes 1. */
    private static void darkWinsAtTatooine(VirtualTableScenario scn) {
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(scn.GetDSCard("tatooine"));
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        assertEquals(1, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void MovingThroughBlackSunFleetThenWinningEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.DSUseCardAction(scn.GetDSCard("fleet"));
        scn.DSChooseCard(scn.GetDSCard("stinger"));
        // Tatooine is the only place it can go, so the game picks it.
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("tatooine"), scn.GetDSCard("stinger").getAtLocation());
        awards.AssertNotEarned(scn.DS, ID);

        scn.SkipToPhase(Phase.BATTLE);
        darkWinsAtTatooine(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void WinningOnALaterTurnEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.DSUseCardAction(scn.GetDSCard("fleet"));
        scn.DSChooseCard(scn.GetDSCard("stinger"));
        // Tatooine is the only place it can go, so the game picks it.
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("tatooine"), scn.GetDSCard("stinger").getAtLocation());

        // No battle this turn; Dark's next turn it battles and wins at Tatooine.
        scn.SkipToDSTurn(Phase.BATTLE);
        darkWinsAtTatooine(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BlackSunRisingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Black Sun Rising", row.name());
        assertEquals("Your [Independent] starship makes a regular move during your control phase through Black Sun Fleet, then wins a battle that turn.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
