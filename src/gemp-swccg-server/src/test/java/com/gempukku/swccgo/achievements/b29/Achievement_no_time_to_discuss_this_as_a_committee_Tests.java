package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * No Time To Discuss This As A Committee (no-time-to-discuss-this-as-a-committee), Plays, 3 points, Light Side.
 * Catalog wording: "Your We're Leaving cancels all remaining battle damage."
 * Dark's Darth Vader (1_168, power 6) battles Light's lone Rebel Trooper (1_28) at Dark's site. Light forfeits the
 * trooper (2 of the 5 damage), has nothing left to forfeit, and places We're Leaving (12_50) or Credits Will Do Fine &
 * We're Leaving (15_32) out of play to cancel the remaining 3. Near miss: Light initiated the battle, so neither card
 * may cancel the damage and Light pays it from the Reserve Deck.
 */
public class Achievement_no_time_to_discuss_this_as_a_committee_Tests {
    private static final String ID = "no-time-to-discuss-this-as-a-committee";

    private static VirtualTableScenario ready(String effect) {
        var scn = B29Harness.scenario(Map.of("trooper", "1_28", "leaving", effect), Map.of("vader", "1_168"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("leaving"));
        return scn;
    }

    /** Dark battles and wins: Vader 6 against the Rebel Trooper's 1, so Light owes 5 and forfeits the trooper (2). */
    private static void darkWinsAndLightForfeits(VirtualTableScenario scn) {
        B29Harness.darkBattlesAndWins(scn, scn.GetDSStartingLocation(), 5);
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.DSPass();
        assertEquals(3, scn.GetUnpaidLSBattleDamage());
    }

    @Test
    public void WereLeavingCancelingTheRemainingDamageEarnsItForLightOnly() {
        var scn = ready("12_50");
        var awards = AchievementRecorder.attach(scn);

        darkWinsAndLightForfeits(scn);
        // We're Leaving is offered in the damage segment once Light has no card left to forfeit.
        scn.LSPass();
        scn.LSUseCardAction(scn.GetLSCard("leaving"), "Cancel all remaining battle damage");
        scn.PassAllResponses();

        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("leaving").getZone());
        assertFalse(scn.IsActiveBattle());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void CreditsWillDoFineAndWereLeavingEarnsItToo() {
        var scn = ready("15_32");
        var awards = AchievementRecorder.attach(scn);

        // The combo is offered right after Light forfeited all its cards that took part in the battle.
        darkWinsAndLightForfeits(scn);
        scn.LSUseCardAction(scn.GetLSCard("leaving"), "Cancel all remaining battle damage");
        scn.PassAllResponses();

        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("leaving").getZone());
        assertFalse(scn.IsActiveBattle());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void InABattleLightInitiatedTheDamageIsPaidAndNothingIsEarned() {
        var scn = ready("12_50");
        var awards = AchievementRecorder.attach(scn);

        // Light battles and loses: 1 against Vader's 6, Light owes 5.
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        assertEquals(5, scn.GetUnpaidLSBattleDamage());
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.DSPass();
        scn.LSPass();
        // No 'cancel' is offered: Light is asked straight away to pay the remaining 3.
        assertEquals(3, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        assertEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("leaving").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void NoTimeToDiscussThisAsACommitteeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("No Time To Discuss This As A Committee", row.name());
        assertEquals("Your We're Leaving cancels all remaining battle damage.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Light Side", row.side());
    }
}
