package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/**
 * They Slipped Away (they-slipped-away), Force group, 1 point.
 * Catalog wording: "An opponent cancels a battle with you, or hides from a battle with you."
 * <p>
 * <b>Retired</b> (Bill, 18 Dec 2026): dropped as an inverse row with no signature card. The catalog keeps the row
 * flagged {@code "retired": true} so awards stored before then still show; these tests prove the moment no longer earns it.
 */
public class Achievement_they_slipped_away_Tests {
    private static final String ID = "they-slipped-away";
    private static final String CANCELER = "not-this-fight";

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
    public void TheySlippedAwayCatalogRowIsRetired() {
        var row = AchievementCatalog.allEntries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("They Slipped Away", row.name());
        assertEquals("An opponent cancels a battle with you, or hides from a battle with you.", row.description());
        assertEquals(1, row.points());
        assertEquals("Battle", row.group());
        assertTrue(row.retired());
        assertFalse(AchievementCatalog.ids().contains(ID));
        assertTrue(AchievementCatalog.entries().stream().noneMatch(e -> e.id().equals(ID)));
    }

    @Test
    public void OpponentCancelingTheBattleNoLongerEarnsIt() {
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

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, CANCELER);
    }

    @Test
    public void OpponentHidingFromTheBattleNoLongerEarnsIt() {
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

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.DS, CANCELER);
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
        awards.AssertNobodyEarned(CANCELER);
    }
}
