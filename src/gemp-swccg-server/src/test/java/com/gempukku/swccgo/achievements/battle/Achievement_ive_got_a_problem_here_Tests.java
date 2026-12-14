package com.gempukku.swccgo.achievements.battle;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * I've Got A Problem Here (ive-got-a-problem-here), Battle, 1 point.
 * Catalog wording: "You take 30 or more battle damage in one battle."
 * <p>
 * The same powers as Intensify Forward Firepower. The player who owes the damage earns this.
 */
public class Achievement_ive_got_a_problem_here_Tests {
    private static final String ID = "ive-got-a-problem-here";

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(
                new HashMap<>(Map.ofEntries(
                        Map.entry("leesub", "1_016"),
                        Map.entry("obiwan", "1_021"),
                        Map.entry("luke", "1_019"),
                        Map.entry("leia", "1_017"),
                        Map.entry("han", "1_011"),
                        Map.entry("biggs", "1_003"),
                        Map.entry("dutch", "1_008"),
                        Map.entry("dodonna", "1_010"),
                        Map.entry("boshek", "1_004"),
                        Map.entry("jek", "1_013"),
                        Map.entry("red", "1_029"),
                        Map.entry("wioslea", "1_033"),
                        Map.entry("momaw", "1_020"),
                        Map.entry("pops", "1_023")
                )),
                new HashMap<>(Map.ofEntries(
                        Map.entry("kitik", "1_183"),
                        Map.entry("vader", "1_168"),
                        Map.entry("tarkin", "1_179"),
                        Map.entry("motti", "1_164"),
                        Map.entry("tagge", "1_178"),
                        Map.entry("ds613", "1_174"),
                        Map.entry("myo", "1_189"),
                        Map.entry("trooper", "1_194"),
                        Map.entry("labria", "1_184")
                )),
                50,
                50,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void IveGotAProblemHereCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I've Got A Problem Here", row.name());
        assertEquals("You take 30 or more battle damage in one battle.", row.description());
        assertEquals(1, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightSideTakingThirtyEarnsItForLightSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 8+6+4+3+3+3+3+1 = 31 against 1: Light owes exactly 30.
        scn.MoveCardsToLocation(site,
                scn.GetDSCard("kitik"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetDSCard("motti"),
                scn.GetDSCard("tagge"), scn.GetDSCard("ds613"), scn.GetDSCard("myo"), scn.GetDSCard("trooper"),
                scn.GetLSCard("leesub"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(30, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LightSideTakingTwentyNineDoesNotEarnIt() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 30 against 1: Light owes 29, one short.
        scn.MoveCardsToLocation(site,
                scn.GetDSCard("kitik"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetDSCard("motti"),
                scn.GetDSCard("tagge"), scn.GetDSCard("ds613"), scn.GetDSCard("myo"),
                scn.GetLSCard("leesub"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(29, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DarkSideTakingThirtyEarnsItForDarkSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 5+3+3+3+2+2+2+2+2+2+2+1+2 = 31 against 1: Dark owes exactly 30.
        scn.MoveCardsToLocation(site,
                scn.GetLSCard("obiwan"), scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("han"),
                scn.GetLSCard("biggs"), scn.GetLSCard("dutch"), scn.GetLSCard("dodonna"), scn.GetLSCard("boshek"),
                scn.GetLSCard("jek"), scn.GetLSCard("red"), scn.GetLSCard("wioslea"), scn.GetLSCard("momaw"),
                scn.GetLSCard("pops"), scn.GetDSCard("labria"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(30, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
