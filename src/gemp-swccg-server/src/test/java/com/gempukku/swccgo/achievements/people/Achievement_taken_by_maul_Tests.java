package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Taken By Maul (taken-by-maul), People, 5 points, Generic.
 * Catalog wording: "Your Maul captures Amidala."
 * <p>
 * I Will Find Them Quickly, Master (11_071) captures Queen Amidala (14_025) when Darth Maul (11_054) is present with her; Dark chooses who seizes her. Maul is Dark only. See {@link CaptureHarness}.
 */
public class Achievement_taken_by_maul_Tests {
    private static final String ID = "taken-by-maul";

    @Test
    public void TakenByMaulCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Taken By Maul", row.name());
        assertEquals("Your Maul captures Amidala.", row.description());
        assertEquals(5, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void MaulSeizesAmidalaAndEarnsItForDarkOnly() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptureHarness.findThemQuickly(scn, "maul");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void StormtrooperSeizingAmidalaIsNotMaul() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Same capture, but the Stormtrooper present is chosen to seize her.
        CaptureHarness.findThemQuickly(scn, "storm1");

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.DS, "take-her-away");
    }

    @Test
    public void MaulCapturingSomeoneElseIsNotAmidala() {
        var scn = CaptureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CaptureHarness.vaderCapturesTrooper(scn);

        awards.AssertNobodyEarned(ID);
    }
}
