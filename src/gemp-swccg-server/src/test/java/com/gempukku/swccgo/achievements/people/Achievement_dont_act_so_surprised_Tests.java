package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Don't Act So Surprised (dont-act-so-surprised), People, 3 points, Generic.
 * Catalog wording: "You break the cover of an opponent's Undercover spy."
 * <p>
 * The achiever row for Blown Cover (Bill, 18 Dec 2026): earned by the player who breaks the cover at the same moment the
 * spy's owner earns Blown Cover. Name: Vader to Leia, A New Hope ("Don't act so surprised, Your Highness. You weren't on
 * any mercy mission this time.").
 * <p>
 * Dark: Lt. Pol Treidum (2_095) draws destiny = Leia's ability 3; Hutt Smooch (6_155) captures undercover Leia ("'cover is
 * broken'"). Light: Yarkora (6_046) draws destiny = Garindan's ability 1. See {@link SpyHarness}.
 */
public class Achievement_dont_act_so_surprised_Tests {
    private static final String ID = "dont-act-so-surprised";
    private static final String BLOWN = "blown-cover";
    private static final String OWN_BREAK = "break-cover";

    @Test
    public void DontActSoSurprisedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Don't Act So Surprised", row.name());
        assertEquals("You break the cover of an opponent's Undercover spy.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
        assertFalse(row.retired());
        assertTrue(AchievementCatalog.ids().contains(ID));
    }

    @Test
    public void TreidumBreakingLeiasCoverEarnsItForDarkOnly() {
        var scn = SpyHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3 = Leia's ability 3.
        SpyHarness.lightPutsLeiaUndercover(scn, "treidum");
        SpyHarness.treidumTestsLeia(scn, 3);
        assertFalse(scn.GetLSCard("leia").isUndercover());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        // Same moment: Light's spy was found out.
        awards.AssertEarned(scn.LS, BLOWN);
        awards.AssertNotEarned(scn.DS, BLOWN);
    }

    @Test
    public void HuttSmoochCapturingUndercoverLeiaEarnsItForDarkOnly() {
        var scn = SpyHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SpyHarness.lightPutsLeiaUndercover(scn, "stormtrooper");
        SpyHarness.huttSmoochCapturesLeia(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, BLOWN);
    }

    @Test
    public void YarkoraBreakingGarindansCoverEarnsItForLightOnly() {
        var scn = SpyHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 1 = Garindan's ability 1.
        SpyHarness.darkPutsGarindanUndercover(scn);
        SpyHarness.yarkoraTestsGarindan(scn, 1);
        assertFalse(scn.GetDSCard("garindan").isUndercover());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, BLOWN);
        awards.AssertNotEarned(scn.LS, BLOWN);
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
        awards.AssertNobodyEarned(BLOWN);
    }

    @Test
    public void BreakingYourOwnSpysCoverDoesNotEarnIt() {
        var scn = SpyHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SpyHarness.darkPutsGarindanUndercover(scn);
        SpyHarness.garindanBreaksCover(scn);

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(BLOWN);
        awards.AssertEarned(scn.DS, OWN_BREAK);
    }

    @Test
    public void LeiaBreakingHerOwnCoverDoesNotEarnIt() {
        var scn = SpyHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SpyHarness.lightPutsLeiaUndercover(scn, "stormtrooper");
        SpyHarness.leiaBreaksCover(scn);

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, OWN_BREAK);
    }
}
