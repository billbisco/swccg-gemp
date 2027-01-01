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
 * Not This Fight (not-this-fight), Force group, 3 points.
 * Catalog wording: "You cancel a battle, or you hide from a battle."
 */
public class Achievement_not_this_fight_Tests {
    private static final String ID = "not-this-fight";
    /** Its old mirror row, retired 18 Dec 2026: no longer earned by the other player. */
    private static final String RETIRED_MIRROR = "they-slipped-away";

    private VirtualTableScenario open() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trap", "5_055");
                }},
                new HashMap<>() {{
                    put("retwin", "5_093");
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
    public void NotThisFightCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Not This Fight", row.name());
        assertEquals("You cancel a battle, or you hide from a battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
    }

    @Test
    public void LightSideCancelsTheBattleWithItsATrap() {
        var scn = open();
        var site = scn.GetDSStartingLocation();
        var trap = scn.GetLSCard("trap");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToHand(trap);
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);

        scn.LSActivateForceCheat(3);
        scn.DSInitiateBattle(site);
        scn.DSPass();
        scn.LSPlayCard(trap, "Cancel battle");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertNobodyEarned(RETIRED_MIRROR);
    }

    @Test
    public void ChiefRetwinHidesFromTheBattle() {
        var scn = open();
        var site = scn.GetDSStartingLocation();
        var retwin = scn.GetDSCard("retwin");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, retwin, scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);

        scn.DSActivateForceCheat(3);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.DSUseCardAction(retwin, "'Hide' from battle");
        scn.PassAllResponses();

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertNobodyEarned(RETIRED_MIRROR);
    }

    @Test
    public void ABattleThatGoesAheadEarnsNothing() {
        var scn = open();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);

        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(RETIRED_MIRROR);
    }
}
