package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Break Cover (break-cover), People, 3 points, Generic.
 * Catalog wording: "Your spy breaks cover."
 * <p>
 * Undercover (2_129 / 2_040): "During your deploy phase, may voluntarily 'break cover' (lose Effect) if at a site." See {@link SpyHarness}.
 */
public class Achievement_break_cover_Tests {
    private static final String ID = "break-cover";

    @Test
    public void BreakCoverCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Break Cover", row.name());
        assertEquals("Your spy breaks cover.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void GarindanBreaksCoverAndEarnsItForDarkOnly() {
        var scn = SpyHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SpyHarness.darkPutsGarindanUndercover(scn);
        SpyHarness.garindanBreaksCover(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LeiaBreaksCoverAndEarnsItForLightOnly() {
        var scn = SpyHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SpyHarness.lightPutsLeiaUndercover(scn, "stormtrooper");
        SpyHarness.leiaBreaksCover(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void OpponentBreakingYourCoverIsNotYouBreakingIt() {
        var scn = SpyHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Pol Treidum draws 3 = Leia's ability: her cover is broken by Dark.
        SpyHarness.lightPutsLeiaUndercover(scn, "treidum");
        SpyHarness.treidumTestsLeia(scn, 3);
        assertFalse(scn.GetLSCard("leia").isUndercover());

        awards.AssertNobodyEarned(ID);
    }
}
