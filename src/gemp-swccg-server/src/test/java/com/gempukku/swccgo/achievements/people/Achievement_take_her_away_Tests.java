package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Take Her Away (take-her-away), People, 3 points, Generic.
 * Catalog wording: "You capture an opponent's character."
 * <p>
 * Vader (1_168) battles a Rebel Trooper; Light forfeits it and Dark plays We Have A Prisoner (2_142), seizing it with Vader. Light has no early card that captures, so only Dark is tested. See {@link CaptureHarness}.
 */
public class Achievement_take_her_away_Tests {
    private static final String ID = "take-her-away";

    @Test
    public void TakeHerAwayCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Take Her Away", row.name());
        assertEquals("You capture an opponent's character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void WeHaveAPrisonerEarnsItForDarkOnly() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptureHarness.vaderCapturesTrooper(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void MaulCapturingAmidalaEarnsItToo() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptureHarness.findThemQuickly(scn, "maul");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ForfeitedNotCapturedEarnsNothing() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Dark keeps We Have A Prisoner in hand: the trooper is forfeited, not captured.
        CaptureHarness.vaderBattlesAndTrooperIsForfeited(scn);
        assertFalse(scn.GetLSCard("trooper").isCaptive());

        awards.AssertNobodyEarned(ID);
    }
}
