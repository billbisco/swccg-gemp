package com.gempukku.swccgo.achievements.battle;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * I'm Hit! (im-hit), Battle group, 1 point.
 * Catalog wording: "You take 10 or more battle damage in one battle."
 * <p>
 * Same tables as Got Him!. The player who owes the damage earns it. 9 is one short.
 */
public class Achievement_im_hit_Tests {
    private static final String ID = "im-hit";

    /** Dark: Kitik 8, DS-61-3 3, DS-61-2 2, Labria 1. Light: Leesub 1, Obi-Wan 5, Luke 3, Leia 3. */
    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leesub", "1_016");
                    put("obiwan", "1_021");
                    put("luke", "1_019");
                    put("leia", "1_017");
                }},
                new HashMap<>() {{
                    put("kitik", "1_183");
                    put("ds613", "1_174");
                    put("ds612", "1_173");
                    put("labria", "1_184");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ImHitCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I'm Hit!", row.name());
        assertEquals("You take 10 or more battle damage in one battle.", row.description());
        assertEquals(1, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TenBattleDamageTakenByLightSideEarnsItForLightSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 8 + 3 = 11 against 1: Light owes exactly 10.
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetDSCard("ds613"), scn.GetLSCard("leesub"));
        scn.DSActivateForceCheat(1);

        darkBattlesAndLightPays(scn, site, 10);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void NineBattleDamageDoesNotEarnIt() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 8 + 2 = 10 against 1: Light owes 9, one short.
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetDSCard("ds612"), scn.GetLSCard("leesub"));
        scn.DSActivateForceCheat(1);

        darkBattlesAndLightPays(scn, site, 9);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TenBattleDamageTakenByDarkSideEarnsItForDarkSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 5 + 3 + 3 = 11 against 1: Dark owes exactly 10.
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetLSCard("luke"), scn.GetLSCard("leia"),
                scn.GetDSCard("labria"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);

        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(10, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoBattlesOfTenEachAreReportedOncePerBattle() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetDSCard("ds613"), scn.GetLSCard("leesub"));
        scn.DSActivateForceCheat(1);
        darkBattlesAndLightPays(scn, site, 10);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(1);
        // 8 + 3 = 11 against 1 again. Leesub is still in play.
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(10, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        assertEquals(2, awards.Count(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    private static void darkBattlesAndLightPays(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl site, int expectedDamage) {
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(expectedDamage, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }
}
