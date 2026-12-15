package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * It Soon Was (it-soon-was), Force group, 1 point.
 * Catalog wording: "An opponent's It's Worse cancels your It Could Be Worse or raises the Force you lose from a battle."
 */
public class Achievement_it_soon_was_Tests {
    private static final String ID = "it-soon-was";
    private static final String WORSE = "its-worse";

    private VirtualTableScenario open() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leesub", "1_016");
                }},
                new HashMap<>() {{
                    put("kitik", "1_183");
                    put("worse", "1_252");
                }},
                20,
                20,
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
    public void ItSoonWasCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("It Soon Was", row.name());
        assertEquals("An opponent's It's Worse cancels your It Could Be Worse or raises the Force you lose from a battle.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
    }

    /** Kitik Keed'kak is power 8. Leesub Sirln is power 1. With no battle destiny, Light owes 7, then 8. */
    @Test
    public void OpponentsItsWorseRaisingBattleLossEarnsIt() {
        var scn = open();
        var site = scn.GetDSStartingLocation();
        var worse = scn.GetDSCard("worse");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToHand(worse);
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetLSCard("leesub"));
        scn.SkipToPhase(Phase.BATTLE);

        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(7, scn.GetUnpaidLSBattleDamage());
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.DSPlayCard(worse, "Increase Force loss by 1");
        scn.PassAllResponses();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, WORSE);
    }

    @Test
    public void BattleDamageWithoutItsWorseEarnsNothing() {
        var scn = open();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetLSCard("leesub"));
        scn.SkipToPhase(Phase.BATTLE);

        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(WORSE);
    }
}
