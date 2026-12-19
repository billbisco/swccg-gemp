package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Blown Cover (blown-cover), People, 1 point, Generic.
 * Catalog wording: "Your spy's cover is broken by an opponent."
 * The inverse of Don't Act So Surprised (dont-act-so-surprised), which the breaker earns at the same moment.
 * <p>
 * Lt. Pol Treidum (2_095) breaks an undercover spy's cover if destiny = spy's ability; Hutt Smooch (6_155) captures an undercover spy ("'cover is broken'"). Both are Dark, so the spy who loses its cover is Light's Leia Organa (ability 3). See {@link SpyHarness}.
 */
public class Achievement_blown_cover_Tests {
    private static final String ID = "blown-cover";

    @Test
    public void BlownCoverCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Blown Cover", row.name());
        assertEquals("Your spy's cover is broken by an opponent.", row.description());
        assertEquals(1, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TreidumBreaksLeiasCoverAndEarnsItForLightOnly() {
        var scn = SpyHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3 = ability 3.
        SpyHarness.lightPutsLeiaUndercover(scn, "treidum");
        SpyHarness.treidumTestsLeia(scn, 3);
        assertFalse(scn.GetLSCard("leia").isUndercover());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void HuttSmoochCapturingLeiaBreaksHerCoverAndEarnsIt() {
        var scn = SpyHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SpyHarness.lightPutsLeiaUndercover(scn, "stormtrooper");
        SpyHarness.huttSmoochCapturesLeia(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TreidumMissingByOneEarnsNothing() {
        var scn = SpyHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2 is not Leia's ability 3: she stays undercover.
        SpyHarness.lightPutsLeiaUndercover(scn, "treidum");
        SpyHarness.treidumTestsLeia(scn, 2);
        assertTrue(scn.GetLSCard("leia").isUndercover());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BreakingYourOwnCoverIsNotBlown() {
        var scn = SpyHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SpyHarness.darkPutsGarindanUndercover(scn);
        SpyHarness.garindanBreaksCover(scn);

        awards.AssertNobodyEarned(ID);
    }
}
