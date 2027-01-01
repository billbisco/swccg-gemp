package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Three Captives (three-captives), People, 3 points, Generic.
 * Catalog wording: "You have 3 captives at once."
 * <p>
 * Earlier captives are escorted by Stormtroopers; the last one is a real capture with We Have A Prisoner. Only Dark can capture with these cards. See {@link CaptureHarness}.
 */
public class Achievement_three_captives_Tests {
    private static final String ID = "three-captives";

    @Test
    public void ThreeCaptivesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Three Captives", row.name());
        assertEquals("You have 3 captives at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeCaptivesAtOnceEarnsItForDarkOnly() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // 2 already held, Vader captures one more: 3 at once.
        CaptureHarness.darkAlreadyHolds(scn, 2);
        CaptureHarness.vaderCapturesTrooper(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals("3", awards.Detail(scn.DS, ID));
    }

    @Test
    public void TwoCaptivesIsOneShort() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // 1 already held, one more: 2 at once.
        CaptureHarness.darkAlreadyHolds(scn, 1);
        CaptureHarness.vaderCapturesTrooper(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FiveAtOnceEarnsTheThreeRowToo() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Counts are at least: 4 held plus one more is 5, which also earns the 3 row.
        CaptureHarness.darkAlreadyHolds(scn, 4);
        CaptureHarness.vaderCapturesTrooper(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("5", awards.Detail(scn.DS, ID));
    }
}
