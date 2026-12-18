package com.gempukku.swccgo.achievements.b12;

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
 * Lock S-foils In Attack Position (lock-s-foils-in-attack-position), Ships and places, 3 points, Light Side.
 * Catalog wording: "You use S-foils, then win a battle that turn at a system or sector in which 2 or more of your X-wings
 * and B-wings participate (any mix: 2 X-wings, 2 B-wings, or 1 of each)."
 * S-foils (7_75) is on Light's side of the table. In its control phase Light locks the S-foils (X-wings and B-wings
 * power +2), then wins a battle at Kashyyyk against a TIE Fighter (1_304).
 * Near misses: the same win without using S-foils; S-foils used but only one X-wing beside a Y-wing (1_147); S-foils
 * used, but the battle is won in Dark's next turn.
 */
public class Achievement_lock_s_foils_in_attack_position_Tests {
    private static final String ID = "lock-s-foils-in-attack-position";

    private static VirtualTableScenario ready(String first, String second) {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "sfoils", "7_75", "xwing", "1_146", "bwing", "7_140", "ywing", "1_147"),
                Map.of("tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("sfoils"));
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard(first), scn.GetLSCard(second), scn.GetDSCard("tie"));
        return scn;
    }

    /** Light's control phase: use 1 Force to lock the S-foils, then go on to the battle phase of the same turn. */
    private static void lockSfoils(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(1);
        scn.LSUseCardAction(scn.GetLSCard("sfoils"), "Lock S-foils in attack position");
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.BATTLE);
    }

    @Test
    public void LockSfoilsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Lock S-foils In Attack Position", row.name());
        assertEquals("You use S-foils, then win a battle that turn at a system or sector in which 2 or more of your X-wings and B-wings participate (any mix: 2 X-wings, 2 B-wings, or 1 of each).", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void LockedSfoilsAndAnXwingAndBwingWinningEarnItForLightOnly() {
        var scn = ready("xwing", "bwing");
        var awards = AchievementRecorder.attach(scn);

        lockSfoils(scn);
        // X-wing 3 + 2 and B-wing 4 + 2 from S-foils = 11 against the TIE's 1: Dark owes 10.
        SpaceBattleHarness.lightWinsBattleThisPhase(scn, scn.GetLSCard("kashyyyk"), 10);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheSameWinWithoutUsingSfoilsEarnsNothing() {
        var scn = ready("xwing", "bwing");
        var awards = AchievementRecorder.attach(scn);

        // X-wing 3 + B-wing 4 = 7 against the TIE's 1: Dark owes 6.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LockedSfoilsWithOnlyOneXwingEarnNothing() {
        var scn = ready("xwing", "ywing");
        var awards = AchievementRecorder.attach(scn);

        lockSfoils(scn);
        // X-wing 3 + 2 from S-foils and Y-wing 2 = 7 against the TIE's 1: Dark owes 6.
        SpaceBattleHarness.lightWinsBattleThisPhase(scn, scn.GetLSCard("kashyyyk"), 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void WinningTheNextTurnEarnsNothing() {
        var scn = ready("xwing", "bwing");
        var awards = AchievementRecorder.attach(scn);
        var kashyyyk = scn.GetLSCard("kashyyyk");

        lockSfoils(scn);
        // S-foils stays locked until Light's next turn; Dark battles in its own turn and loses.
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.DSInitiateBattle(kashyyyk);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.LSWonBattle());
        // X-wing 3 + 2 and B-wing 4 + 2 from S-foils = 11 against the TIE's 1: Dark owes 10.
        assertEquals(10, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }
}
