package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Your Feeble Skills Are No Match For The Power Of The Dark Side
 * (your-feeble-skills-are-no-match-for-the-power-of-the-dark-side), Objectives group, 5 points, Dark Side.
 * Catalog wording: "Your Vader wins the Take Your Father's Place duel."
 * <p>
 * Played by {@link FathersPlaceDuel}. Its inverse row is I'll Never Turn To The Dark Side.
 */
public class Achievement_your_feeble_skills_are_no_match_for_the_power_of_the_dark_side_Tests {
    private static final String ID = "your-feeble-skills-are-no-match-for-the-power-of-the-dark-side";

    @Test
    public void YourFeebleSkillsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Your Feeble Skills Are No Match For The Power Of The Dark Side", row.name());
        assertEquals("Your Vader wins the Take Your Father's Place duel.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Vader 6 + 7 + 6 = 19 against Luke 0 + 1 + 4 = 5: Vader wins and Light loses 3 Force. */
    @Test
    public void VaderWinningTheDuelEarnsItForDarkOnly() {
        var scn = FathersPlaceDuel.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        FathersPlaceDuel.captureLuke(scn);
        int lifeBefore = scn.GetLSLifeForceRemaining();

        FathersPlaceDuel.duel(scn, 1, 0, 6, 7);
        scn.LSExpectDecision("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        // Light's 2 stacked destiny cards added 2 to its Life Force; Light then lost 3.
        assertEquals(lifeBefore + 2 - 3, scn.GetLSLifeForceRemaining());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** Luke 7 + 7 + 4 = 18 against Vader 1 + 0 + 6 = 7: Luke wins, so Vader did not. */
    @Test
    public void LukeWinningTheDuelDoesNotEarnIt() {
        var scn = FathersPlaceDuel.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        FathersPlaceDuel.captureLuke(scn);
        int lifeBefore = scn.GetLSLifeForceRemaining();

        FathersPlaceDuel.duel(scn, 7, 7, 0, 1);

        // Light's 2 stacked destiny cards added 2 to its Life Force; Light lost no Force.
        assertEquals(lifeBefore + 2, scn.GetLSLifeForceRemaining());
        awards.AssertNobodyEarned(ID);
    }
}
