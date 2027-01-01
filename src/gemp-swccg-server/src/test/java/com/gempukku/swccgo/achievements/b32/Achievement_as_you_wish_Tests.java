package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * As You Wish (as-you-wish), Battle, 5 points, Dark Side.
 * Catalog wording: "Your Hidden Weapons captures an opponent's character."
 * <p>
 * Played with real cards in {@link CaptureTable}: Boba Fett battles a Rebel Trooper and plays Hidden Weapons. Only a
 * destiny of 2 or 3 captures; 4 or 5 is a 'hit' and 6 or more makes the character lost.
 */
public class Achievement_as_you_wish_Tests {
    private static final String ID = "as-you-wish";

    @Test
    public void AsYouWishCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("As You Wish", row.name());
        assertEquals("Your Hidden Weapons captures an opponent's character.", row.description());
        assertEquals(5, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void HiddenWeaponsDrawingTwoCapturesTheTrooperAndEarnsItForDarkOnly() {
        var scn = CaptureTable.table();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2: "character immediately captured". Boba Fett, the only escort present, seizes it.
        CaptureTable.bobaPlaysHiddenWeapons(scn, 2);
        scn.DSChooseOption("Seize");
        scn.PassAllResponses();

        assertTrue(scn.GetLSCard("trooper").isCaptive());
        assertEquals(scn.GetDSCard("boba"), scn.GetLSCard("trooper").getAttachedTo());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Rebel Trooper", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void HiddenWeaponsDrawingSixMakesTheTrooperLostAndEarnsNothing() {
        var scn = CaptureTable.table();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 6: "character immediately lost", not captured.
        CaptureTable.bobaPlaysHiddenWeapons(scn, 6);

        assertFalse(scn.GetLSCard("trooper").isCaptive());
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("trooper")));
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void WeHaveAPrisonerCapturingEarnsNothing() {
        var scn = CaptureTable.table();
        var awards = AchievementRecorder.attach(scn);

        // A capture by another card (We Have A Prisoner) is not Hidden Weapons.
        CaptureTable.vaderCapturesTrooper(scn);

        awards.AssertNobodyEarned(ID);
    }
}
