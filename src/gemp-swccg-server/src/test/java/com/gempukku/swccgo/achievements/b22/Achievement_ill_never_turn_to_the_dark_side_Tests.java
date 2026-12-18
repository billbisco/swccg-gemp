package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I'll Never Turn To The Dark Side (ill-never-turn-to-the-dark-side), Objectives group, 1 point, Light Side.
 * Catalog wording: "Your Luke loses the Take Your Father's Place duel."
 * <p>
 * The inverse row of Your Feeble Skills Are No Match For The Power Of The Dark Side, played by
 * {@link FathersPlaceDuel}.
 */
public class Achievement_ill_never_turn_to_the_dark_side_Tests {
    private static final String ID = "ill-never-turn-to-the-dark-side";

    @Test
    public void IllNeverTurnToTheDarkSideCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I'll Never Turn To The Dark Side", row.name());
        assertEquals("Your Luke loses the Take Your Father's Place duel.", row.description());
        assertEquals(1, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Luke 0 + 1 + 4 = 5 against Vader 6 + 7 + 6 = 19: Luke loses and Light loses 3 Force. */
    @Test
    public void LukeLosingTheDuelEarnsItForLightOnly() {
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
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** Luke 7 + 7 + 4 = 18 against Vader 1 + 0 + 6 = 7: Luke wins the duel. */
    @Test
    public void LukeWinningTheDuelDoesNotEarnIt() {
        var scn = FathersPlaceDuel.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        FathersPlaceDuel.captureLuke(scn);
        int lifeBefore = scn.GetLSLifeForceRemaining();

        FathersPlaceDuel.duel(scn, 7, 7, 0, 1);

        assertEquals(lifeBefore + 2, scn.GetLSLifeForceRemaining());
        awards.AssertNobodyEarned(ID);
    }
}
