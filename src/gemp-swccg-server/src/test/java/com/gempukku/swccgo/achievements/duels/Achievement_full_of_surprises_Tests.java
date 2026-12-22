package com.gempukku.swccgo.achievements.duels;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Full of Surprises (full-of-surprises), Jedi &amp; Sith, 3 points (5 until Bill, 21 Dec 2026: any duel now).
 * Catalog wording: "You win a duel against Vader."
 * <p>
 * Any duel counts (Bill, 21 Dec 2026; it was Epic Duels only, 5 points). Besides the Epic Duel
 * ({@link CircleEpicDuelHarness}), Take Your Father's Place's Luke/Vader duel ({@link FathersPlaceDuelHarness}).
 */
public class Achievement_full_of_surprises_Tests {
    private static final String ID = "full-of-surprises";

    @Test
    public void FullOfSurprisesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Full of Surprises", row.name());
        assertEquals("You win a duel against Vader.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jedi & Sith", row.group());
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

    @Test
    public void LukeWinningTheTakeYourFathersPlaceDuelEarnsItForLightSideOnly() {
        var scn = FathersPlaceDuelHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        FathersPlaceDuelHarness.lukeWinsButDoesNotCross(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void VaderWinningTheTakeYourFathersPlaceDuelDoesNotEarnIt() {
        var scn = FathersPlaceDuelHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        FathersPlaceDuelHarness.vaderWins(scn);

        awards.AssertNobodyEarned(ID);
    }
}
