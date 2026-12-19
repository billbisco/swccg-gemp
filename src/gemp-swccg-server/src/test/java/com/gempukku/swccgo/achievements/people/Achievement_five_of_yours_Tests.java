package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Five Of Yours (five-of-yours), People, 1 point, Generic.
 * Catalog wording: "An opponent has 5 of your characters captive at once."
 * <p>
 * Dark holds Light's Rebel Troopers; the last one is a real capture with We Have A Prisoner. See {@link CaptureHarness}.
 */
public class Achievement_five_of_yours_Tests {
    private static final String ID = "five-of-yours";

    @Test
    public void FiveOfYoursCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Five Of Yours", row.name());
        assertEquals("An opponent has 5 of your characters captive at once.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FiveCaptivesAtOnceEarnsItForLightOnly() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // 4 already held, Vader captures one more: 5 at once.
        CaptureHarness.darkAlreadyHolds(scn, 4);
        CaptureHarness.vaderCapturesTrooper(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals("5", awards.Detail(scn.LS, ID));
    }

    @Test
    public void FourCaptivesIsOneShort() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // 3 already held, one more: 4 at once.
        CaptureHarness.darkAlreadyHolds(scn, 3);
        CaptureHarness.vaderCapturesTrooper(scn);

        awards.AssertNobodyEarned(ID);
    }
}
