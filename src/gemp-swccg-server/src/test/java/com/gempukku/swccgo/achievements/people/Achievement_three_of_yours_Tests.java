package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Three Of Yours (three-of-yours), People, 1 point, Generic.
 * Catalog wording: "An opponent has 3 of your characters captive at once."
 * <p>
 * Dark holds Light's Rebel Troopers; the last one is a real capture with We Have A Prisoner. See {@link CaptureHarness}.
 */
public class Achievement_three_of_yours_Tests {
    private static final String ID = "three-of-yours";

    @Test
    public void ThreeOfYoursCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Three Of Yours", row.name());
        assertEquals("An opponent has 3 of your characters captive at once.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeCaptivesAtOnceEarnsItForLightOnly() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // 2 already held, Vader captures one more: 3 at once.
        CaptureHarness.darkAlreadyHolds(scn, 2);
        CaptureHarness.vaderCapturesTrooper(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals("3", awards.Detail(scn.LS, ID));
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

        awards.AssertEarned(scn.LS, ID);
        assertEquals("5", awards.Detail(scn.LS, ID));
    }
}
