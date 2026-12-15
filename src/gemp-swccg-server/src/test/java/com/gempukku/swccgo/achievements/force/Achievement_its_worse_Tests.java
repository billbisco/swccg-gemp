package com.gempukku.swccgo.achievements.force;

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
 * It's Worse (its-worse), Force group, 3 points.
 * Catalog wording: "Your It's Worse cancels It Could Be Worse, or raises Force an opponent loses from a battle."
 */
public class Achievement_its_worse_Tests {
    private static final String ID = "its-worse";
    private static final String MIRROR = "it-soon-was";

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
    public void ItsWorseCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("It's Worse", row.name());
        assertEquals("Your It's Worse cancels It Could Be Worse, or raises Force an opponent loses from a battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
    }

    /** Kitik Keed'kak is power 8. Leesub Sirln is power 1. With no battle destiny, Light owes 7. */
    @Test
    public void RaisingBattleForceLossEarnsItForDarkSide() {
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
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, MIRROR);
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
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
    }
}
