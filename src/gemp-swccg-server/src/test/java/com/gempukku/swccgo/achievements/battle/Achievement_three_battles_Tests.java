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
 * Three Battles, Battle group, 3 points.
 * Catalog wording: "You start 3 battles in one turn."
 * At least 3. Each battle here is a tie: power 1 against power 1, and neither side has ability 4, so nobody draws destiny.
 */
public class Achievement_three_battles_Tests {
    private static final String ID = "three-battles";

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("r1", "1_028");
                    put("r2", "1_028");
                    put("r3", "1_028");
                }},
                new HashMap<>() {{
                    put("s1", "1_194");
                    put("s2", "1_194");
                    put("s3", "1_194");
                    put("corridor", "5_173");
                    put("dining", "5_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ThreeBattlesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Three Battles", row.name());
        assertEquals("You start 3 battles in one turn.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeBattlesStartedByDarkSideEarnsThreeBattlesForDarkSideOnly() {
        var scn = scenario();
        var awards = placeTroopers(scn);

        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        darkBattle(scn, scn.GetLSStartingLocation());
        darkBattle(scn, scn.GetDSCard("corridor"));
        darkBattle(scn, scn.GetDSCard("dining"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoBattlesDoNotEarnThreeBattles() {
        var scn = scenario();
        var awards = placeTroopers(scn);

        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.BATTLE);
        darkBattle(scn, scn.GetLSStartingLocation());
        darkBattle(scn, scn.GetDSCard("corridor"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreeBattlesStartedByLightSideEarnsThreeBattlesForLightSideOnly() {
        var scn = scenario();
        var awards = placeTroopers(scn);

        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        lightBattle(scn, scn.GetLSStartingLocation());
        lightBattle(scn, scn.GetDSCard("corridor"));
        lightBattle(scn, scn.GetDSCard("dining"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThreeBattlesOnEachOfTwoTurnsAreReportedTwice() {
        var scn = scenario();
        var awards = placeTroopers(scn);

        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        darkBattle(scn, scn.GetLSStartingLocation());
        darkBattle(scn, scn.GetDSCard("corridor"));
        darkBattle(scn, scn.GetDSCard("dining"));
        assertEquals(1, awards.Count(scn.DS, ID));

        // The next Dark turn is a new turn, so the same three sites count again.
        scn.EnsureDSForcePile(3);
        scn.SkipToDSTurn(Phase.BATTLE);
        darkBattle(scn, scn.GetLSStartingLocation());
        darkBattle(scn, scn.GetDSCard("corridor"));
        darkBattle(scn, scn.GetDSCard("dining"));

        assertEquals(2, awards.Count(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    private static AchievementRecorder placeTroopers(VirtualTableScenario scn) {
        var chasm = scn.GetLSStartingLocation();
        var corridor = scn.GetDSCard("corridor");
        var dining = scn.GetDSCard("dining");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(dining);
        scn.MoveCardsToLocation(chasm, scn.GetDSCard("s1"), scn.GetLSCard("r1"));
        scn.MoveCardsToLocation(corridor, scn.GetDSCard("s2"), scn.GetLSCard("r2"));
        scn.MoveCardsToLocation(dining, scn.GetDSCard("s3"), scn.GetLSCard("r3"));
        return awards;
    }

    /**
     * Power 1 against power 1. Neither ability reaches 4, so the battle ends with no destiny and no damage.
     * Starting a battle asks the opponent next, so the opponent passes before another battle can be started.
     */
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
