package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * They All Broke-ed (they-all-broke-ed), Ships and places, 1 point, Dark Side.
 * Catalog wording: "An opponent blows away your Blockade Flagship."
 * The mirror of Now This Is Podracing!: Dark earns it when Light's Bravo Fighter blows away its Flagship.
 */
public class Achievement_they_all_broke_ed_Tests {
    private static final String ID = "they-all-broke-ed";

    @Test
    public void TheyAllBrokeEdCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("They All Broke-ed", row.name());
        assertEquals("An opponent blows away your Blockade Flagship.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TheFlagshipBlownAwayEarnsItForDarkOnly() {
        var scn = FlagshipHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 7, more than 6.
        FlagshipHarness.blowAway(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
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
