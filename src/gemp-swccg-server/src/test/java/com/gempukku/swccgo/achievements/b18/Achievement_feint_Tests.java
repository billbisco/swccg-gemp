package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Feint (feint), Battle group, 3 points, Generic.
 * Catalog wording: "You cancel a battle that you initiated, or end it early by leaving one side with no cards in it."
 * <p>
 * Cancel: the player who cancels the battle is the one who initiated it (It's A Trap! on Light's own battle). End
 * early: the battle ends without being canceled and before the damage segment, because the initiator's own card hid,
 * was excluded or moved away (Chief Retwin hiding alone; Hyper Escape taking Light's only starship away). A battle
 * canceled by the other player, or one that goes on to the damage segment, does not count. See FeintTable.
 */
public class Achievement_feint_Tests {
    private static final String ID = "feint";

    @Test
    public void FeintCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Feint", row.name());
        assertEquals("You cancel a battle that you initiated, or end it early by leaving one side with no cards in it.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightCancelsItsOwnBattleWithItsATrapAndEarnsItForLightOnly() {
        var scn = FeintTable.ground();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        FeintTable.lightCancelsItsOwnBattle(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("It's A Trap!", awards.Detail(scn.LS, ID));
        assertEquals(1, awards.Count(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ChiefRetwinHidingAloneEndsDarksBattleEarlyAndEarnsItForDarkOnly() {
        var scn = FeintTable.ground();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        FeintTable.darkHidesRetwin(scn, 0);
        // Dark's side is empty: the battle is over before the damage segment.
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void HyperEscapeFromItsOwnBattleEarnsItForLightOnly() {
        var scn = FeintTable.space();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        FeintTable.lightHyperEscapesFromItsOwnBattle(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void CancelingAnOpponentsBattleDoesNotEarnIt() {
        var scn = FeintTable.ground();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        FeintTable.lightCancelsDarksBattle(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void HidingWhileAStormtrooperStaysInTheBattleDoesNotEarnIt() {
        var scn = FeintTable.ground();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // A Stormtrooper stays on Dark's side, so the battle goes on: power 1 against 1, a tie.
        FeintTable.darkHidesRetwin(scn, 1);
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }
}
