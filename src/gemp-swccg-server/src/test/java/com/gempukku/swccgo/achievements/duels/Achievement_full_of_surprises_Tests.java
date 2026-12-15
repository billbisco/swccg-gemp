package com.gempukku.swccgo.achievements.duels;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Full of Surprises (full-of-surprises), Duels and Lightsaber Combat, 5 points.
 * Catalog wording: "You win an Epic Duel against Vader."
 */
public class Achievement_full_of_surprises_Tests {
    private static final String ID = "full-of-surprises";

    @Test
    public void FullOfSurprisesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Full of Surprises", row.name());
        assertEquals("You win an Epic Duel against Vader.", row.description());
        assertEquals(5, row.points());
        assertEquals("Duels and Lightsaber Combat", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void WinningAnEpicDuelAgainstVaderEarnsItForLightSideOnly() {
        var scn = CircleEpicDuelHarness.ready(true);
        var awards = AchievementRecorder.attach(scn);

        CircleEpicDuelHarness.vaderLoses(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ObiWanLosingAnEpicDuelDoesNotEarnIt() {
        var scn = CircleEpicDuelHarness.ready(false);
        var awards = AchievementRecorder.attach(scn);

        CircleEpicDuelHarness.obiLoses(scn);

        awards.AssertNobodyEarned(ID);
    }
}
