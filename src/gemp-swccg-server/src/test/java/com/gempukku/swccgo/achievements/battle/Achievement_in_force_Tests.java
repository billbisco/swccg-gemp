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
 * In Force (in-force), Battle group, 3 points.
 * Catalog wording: "You have 3 copies of the same non-unique card in one battle."
 * Three Stormtroopers, or three Rebel Troopers. Two Stormtroopers plus DS-61-2 do not.
 */
public class Achievement_in_force_Tests {
    private static final String ID = "in-force";

    /** Stormtrooper and Rebel Trooper are non-unique, power 1. DS-61-2 is a different unique trooper, power 2. */
    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leesub", "1_016");
                    put("r1", "1_028");
                    put("r2", "1_028");
                    put("r3", "1_028");
                }},
                new HashMap<>() {{
                    put("labria", "1_184");
                    put("s1", "1_194");
                    put("s2", "1_194");
                    put("s3", "1_194");
                    put("ds612", "1_173");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void InForceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("In Force", row.name());
        assertEquals("You have 3 copies of the same non-unique card in one battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeStormtroopersEarnItForDarkSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 1 + 1 + 1 = 3 against Leesub's 1. Ability 3, so nobody draws destiny. Light owes 2.
        scn.MoveCardsToLocation(site, scn.GetDSCard("s1"), scn.GetDSCard("s2"), scn.GetDSCard("s3"), scn.GetLSCard("leesub"));
        scn.DSActivateForceCheat(1);

        darkBattlesAndLightPays(scn, site, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoStormtroopersPlusADifferentTrooperDoNotEarnIt() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Two Stormtroopers and DS-61-2. 1 + 1 + 2 = 4 against 1. The draw from ability 4 is declined.
        scn.MoveCardsToLocation(site, scn.GetDSCard("s1"), scn.GetDSCard("s2"), scn.GetDSCard("ds612"), scn.GetLSCard("leesub"));
        scn.DSActivateForceCheat(1);

        darkBattlesAndLightPays(scn, site, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreeRebelTroopersEarnItForLightSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 1 + 1 + 1 = 3 against Labria's 1. Ability 3, so nobody draws destiny. Dark owes 2.
        scn.MoveCardsToLocation(site, scn.GetLSCard("r1"), scn.GetLSCard("r2"), scn.GetLSCard("r3"), scn.GetDSCard("labria"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);

        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(2, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoBattlesWithThreeStormtroopersAreReportedOncePerBattle() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("s1"), scn.GetDSCard("s2"), scn.GetDSCard("s3"), scn.GetLSCard("leesub"));
        scn.DSActivateForceCheat(1);
        darkBattlesAndLightPays(scn, site, 2);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(1);
        // The damage came from the Reserve Deck, so the same three Stormtroopers battle again.
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(2, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        assertEquals(2, awards.Count(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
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
