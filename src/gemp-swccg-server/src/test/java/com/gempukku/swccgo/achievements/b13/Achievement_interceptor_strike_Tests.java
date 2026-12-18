package com.gempukku.swccgo.achievements.b13;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Interceptor Strike (interceptor-strike), Ships and places, 3 points, Dark Side.
 * Dark's TIE Interceptor (9_175) carries an SFS L-s7.2 TIE Cannon (9_181) at Kashyyyk (2_64) against Light's X-wing
 * (1_146). The TIE Interceptor may fire one starship weapon aboard twice in each battle; Dark fires the cannon twice in
 * one battle. Near misses: the cannon fires once; the cannon fires once in each of two battles.
 */
public class Achievement_interceptor_strike_Tests {
    private static final String ID = "interceptor-strike";

    private static VirtualTableScenario ready() {
        var scn = TieHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146"),
                Map.of("interceptor", "9_175", "cannon", "9_181"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"), scn.GetDSCard("interceptor"));
        scn.AttachCardsTo(scn.GetDSCard("interceptor"), scn.GetDSCard("cannon"));
        return scn;
    }

    /** Dark's next battle phase: it initiates a battle at Kashyyyk and reaches its weapons segment actions. */
    private static void startBattle(VirtualTableScenario scn) {
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetLSCard("kashyyyk"));
        scn.PassBattleStartResponses();
    }

    /** Fires the cannon (1 Force) at the X-wing with a weapon destiny of 1, which misses its defense value (maneuver 4). */
    private static void fireAtTheXwing(VirtualTableScenario scn) {
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(scn.GetDSCard("cannon"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
    }

    /** After Dark's weapon, Light and Dark pass the weapons segment, no battle destiny is drawn, Light pays the damage. */
    private static void finishBattle(VirtualTableScenario scn) {
        scn.LSExpectDecision("Choose weapons segment action");
        scn.LSPass();
        scn.DSPass();
        scn.SkipToDamageSegment(false);
        // TIE Interceptor 3 (+1 present with an X-wing) = 4 against the X-wing's 3: Light owes 1.
        assertEquals(1, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void InterceptorStrikeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Interceptor Strike", row.name());
        assertEquals("Your TIE Interceptor fires the same weapon twice in one battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
    @Test
    public void FiringTheCannonTwiceInOneBattleEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        startBattle(scn);

        fireAtTheXwing(scn);
        awards.AssertNotEarned(scn.DS, ID);
        // Weapons segment actions alternate: Light passes, then the TIE Interceptor fires the cannon a second time.
        scn.LSExpectDecision("Choose weapons segment action");
        scn.LSPass();
        fireAtTheXwing(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FiringTheCannonOnceEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        startBattle(scn);

        fireAtTheXwing(scn);
        finishBattle(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FiringOnceInEachOfTwoBattlesEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        startBattle(scn);
        fireAtTheXwing(scn);
        finishBattle(scn);
        startBattle(scn);
        fireAtTheXwing(scn);
        finishBattle(scn);

        awards.AssertNobodyEarned(ID);
    }
}
