package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * A Traitor (a-traitor), People, 1 point, Generic.
 * Catalog wording: "Your character is captured."
 * <p>
 * Vader (1_168) battles a Rebel Trooper; Light forfeits it and Dark plays We Have A Prisoner (2_142), seizing it with Vader. See {@link CaptureHarness}.
 */
public class Achievement_a_traitor_Tests {
    private static final String ID = "a-traitor";

    @Test
    public void ATraitorCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("A Traitor", row.name());
        assertEquals("Your character is captured.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TrooperCapturedEarnsItForLightOnly() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptureHarness.vaderCapturesTrooper(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AmidalaCapturedByMaulEarnsItToo() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptureHarness.findThemQuickly(scn, "maul");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ForfeitedNotCapturedEarnsNothing() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptureHarness.vaderBattlesAndTrooperIsForfeited(scn);
        assertFalse(scn.GetLSCard("trooper").isCaptive());

        awards.AssertNobodyEarned(ID);
    }
}
