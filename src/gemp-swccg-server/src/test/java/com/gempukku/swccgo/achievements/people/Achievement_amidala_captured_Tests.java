package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Amidala Captured (amidala-captured), People, 1 point, Generic.
 * Catalog wording: "Your Amidala is captured by Maul."
 * <p>
 * I Will Find Them Quickly, Master (11_071) captures Queen Amidala (14_025) when Darth Maul (11_054) is present with her. See {@link CaptureHarness}.
 */
public class Achievement_amidala_captured_Tests {
    private static final String ID = "amidala-captured";

    @Test
    public void AmidalaCapturedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Amidala Captured", row.name());
        assertEquals("Your Amidala is captured by Maul.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void AmidalaSeizedByMaulEarnsItForLightOnly() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptureHarness.findThemQuickly(scn, "maul");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AmidalaSeizedByAStormtrooperIsNotMaul() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptureHarness.findThemQuickly(scn, "storm1");

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, "a-traitor");
    }
}
