package com.gempukku.swccgo.achievements.duels;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Obi-Wan Has Taught You Well (obi-wan-has-taught-you-well), Duels and Lightsaber Combat, 1 point.
 * Catalog wording: "Your Vader loses a duel."
 * <p>
 * Any duel counts (Bill, 21 Dec 2026; it was Epic Duels only). Besides the Epic Duel ({@link CircleEpicDuelHarness}),
 * Take Your Father's Place's Luke/Vader duel ({@link FathersPlaceDuelHarness}).
 */
public class Achievement_obi_wan_has_taught_you_well_Tests {
    private static final String ID = "obi-wan-has-taught-you-well";

    @Test
    public void ObiWanHasTaughtYouWellCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Obi-Wan Has Taught You Well", row.name());
        assertEquals("Your Vader loses a duel.", row.description());
        assertEquals(1, row.points());
        assertEquals("Jedi & Sith", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void VaderLosingAnEpicDuelEarnsItForDarkSideOnly() {
        var scn = CircleEpicDuelHarness.ready(true);
        var awards = AchievementRecorder.attach(scn);

        CircleEpicDuelHarness.vaderLoses(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ObiWanLosingAnEpicDuelDoesNotEarnIt() {
        var scn = CircleEpicDuelHarness.ready(false);
        var awards = AchievementRecorder.attach(scn);

        CircleEpicDuelHarness.obiLoses(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void VaderLosingTheTakeYourFathersPlaceDuelEarnsItForDarkSideOnly() {
        var scn = FathersPlaceDuelHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        FathersPlaceDuelHarness.lukeWinsButDoesNotCross(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void VaderWinningTheTakeYourFathersPlaceDuelDoesNotEarnIt() {
        var scn = FathersPlaceDuelHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        FathersPlaceDuelHarness.vaderWins(scn);

        awards.AssertNobodyEarned(ID);
    }
}
