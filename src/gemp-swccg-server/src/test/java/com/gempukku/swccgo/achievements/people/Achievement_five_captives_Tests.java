package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Five Captives (five-captives), People, 5 points, Generic.
 * Catalog wording: "You have 5 captives at once."
 * <p>
 * Earlier captives are escorted by Stormtroopers; the last one is a real capture with We Have A Prisoner. Only Dark can capture with these cards. See {@link CaptureHarness}.
 */
public class Achievement_five_captives_Tests {
    private static final String ID = "five-captives";

    @Test
    public void FiveCaptivesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Five Captives", row.name());
        assertEquals("You have 5 captives at once.", row.description());
        assertEquals(5, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FiveCaptivesAtOnceEarnsItForDarkOnly() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // 4 already held, Vader captures one more: 5 at once.
        CaptureHarness.darkAlreadyHolds(scn, 4);
        CaptureHarness.vaderCapturesTrooper(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals("5", awards.Detail(scn.DS, ID));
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
