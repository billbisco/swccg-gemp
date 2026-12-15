package com.gempukku.swccgo.achievements.battle;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Four Battles, Battle group, 5 points.
 * Catalog wording: "You start 4 battles in one turn."
 * Starting the fourth also earns Three Battles, reported once when the third battle started.
 */
public class Achievement_four_battles_Tests {
    private static final String ID = "four-battles";

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("r1", "1_028");
                    put("r2", "1_028");
                    put("r3", "1_028");
                    put("r4", "1_028");
                }},
                new HashMap<>() {{
                    put("s1", "1_194");
                    put("s2", "1_194");
                    put("s3", "1_194");
                    put("s4", "1_194");
                    put("corridor", "5_173");
                    put("dining", "5_168");
                    put("lower", "5_171");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FourBattlesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Four Battles", row.name());
        assertEquals("You start 4 battles in one turn.", row.description());
        assertEquals(5, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FourBattlesStartedByDarkSideEarnsFourAndThreeForDarkSideOnly() {
        var scn = scenario();
        var awards = placeTroopers(scn);

        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        darkBattle(scn, scn.GetLSStartingLocation());
        darkBattle(scn, scn.GetDSCard("corridor"));
        darkBattle(scn, scn.GetDSCard("dining"));
        assertEquals(1, awards.Count(scn.DS, "three-battles"));
        darkBattle(scn, scn.GetDSCard("lower"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, "three-battles");
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeBattlesDoNotEarnFourBattles() {
        var scn = scenario();
        var awards = placeTroopers(scn);

        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        darkBattle(scn, scn.GetLSStartingLocation());
        darkBattle(scn, scn.GetDSCard("corridor"));
        darkBattle(scn, scn.GetDSCard("dining"));

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.DS, "three-battles");
    }

    @Test
    public void FourBattlesStartedByLightSideEarnsFourBattlesForLightSideOnly() {
        var scn = scenario();
        var awards = placeTroopers(scn);

        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        lightBattle(scn, scn.GetLSStartingLocation());
        lightBattle(scn, scn.GetDSCard("corridor"));
        lightBattle(scn, scn.GetDSCard("dining"));
        lightBattle(scn, scn.GetDSCard("lower"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, "three-battles");
        awards.AssertNotEarned(scn.DS, ID);
    }

    private static AchievementRecorder placeTroopers(VirtualTableScenario scn) {
        var chasm = scn.GetLSStartingLocation();
        var corridor = scn.GetDSCard("corridor");
        var dining = scn.GetDSCard("dining");
        var lower = scn.GetDSCard("lower");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(dining);
        scn.MoveLocationToTable(lower);
        scn.MoveCardsToLocation(chasm, scn.GetDSCard("s1"), scn.GetLSCard("r1"));
        scn.MoveCardsToLocation(corridor, scn.GetDSCard("s2"), scn.GetLSCard("r2"));
        scn.MoveCardsToLocation(dining, scn.GetDSCard("s3"), scn.GetLSCard("r3"));
        scn.MoveCardsToLocation(lower, scn.GetDSCard("s4"), scn.GetLSCard("r4"));
        return awards;
    }

    /** Starting a battle asks the opponent next, so the opponent passes before another battle can be started. */
    private static void darkBattle(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.DSExpectDecision("Choose Battle action or Pass");
        scn.DSInitiateBattle(site);
        finishTie(scn);
        scn.LSExpectDecision("Choose Battle action or Pass");
        scn.LSPass();
    }

    private static void lightBattle(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.LSExpectDecision("Choose Battle action or Pass");
        scn.LSInitiateBattle(site);
        finishTie(scn);
        scn.DSExpectDecision("Choose Battle action or Pass");
        scn.DSPass();
    }

    private static void finishTie(VirtualTableScenario scn) {
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        var decision = scn.GetCurrentDecision();
        assertFalse(decision == null ? "no decision" : decision.getText(), scn.IsActiveBattle());
    }
}
