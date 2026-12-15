package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Now This Is Podracing! (now-this-is-podracing), Ships and places, 5 points, Light Side.
 * Catalog wording: "Your Bravo Fighter blows away the Blockade Flagship."
 * Bravo Fighter, landed aboard the Flagship, blows it away on destiny > 6.
 */
public class Achievement_now_this_is_podracing_Tests {
    private static final String ID = "now-this-is-podracing";

    @Test
    public void NowThisIsPodracingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Now This Is Podracing!", row.name());
        assertEquals("Your Bravo Fighter blows away the Blockade Flagship.", row.description());
        assertEquals(5, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void BravoFighterBlowingAwayTheFlagshipEarnsItForLightOnly() {
        var scn = FlagshipHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 7, more than 6.
        FlagshipHarness.blowAway(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AFailedAttemptEarnsNothing() {
        var scn = FlagshipHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 6, not more than 6.
        FlagshipHarness.miss(scn);

        awards.AssertNobodyEarned(ID);
    }
}
