package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.achievements.duels.FathersPlaceDuelHarness;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * NOOOOOOOOOOOO! (noooooooooooo), People, 3 points, Light Side.
 * Catalog wording: "Your Luke is crossed to the Dark Side."
 * <p>
 * Any crossing counts (Bill, 21 Dec 2026; it was Epic Duels only): also Take Your Father's Place, where Luke wins the
 * Luke/Vader duel and the destiny (plus 3 per card on Insignificant Rebellion) is more than 12. That crossing totally
 * depletes Light's Life Force and ends the game in the same action; the earn comes first, while the game is still
 * running, so the in-game notice still shows ({@link FathersPlaceDuelHarness}).
 */
public class Achievement_noooooooooooo_Tests {
    private static final String ID = "noooooooooooo";

    @Test
    public void NooooooooooooCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("NOOOOOOOOOOOO!", row.name());
        assertEquals("Your Luke is crossed to the Dark Side.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jedi & Sith", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void LukeCrossedInAnEpicDuelEarnsItForLightSideOnly() {
        var scn = EpicDuelHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        EpicDuelHarness.lukeLoses(scn, true);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LukeLostInsteadOfCrossedDoesNotEarnIt() {
        var scn = EpicDuelHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        EpicDuelHarness.lukeLoses(scn, false);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LukeCrossedByTakeYourFathersPlaceEarnsItForLightBeforeTheGameEnds() {
        var scn = FathersPlaceDuelHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        FathersPlaceDuelHarness.lukeWinsAndCrosses(scn);

        awards.AssertEarnedBeforeGameEnded(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TakeYourFathersPlaceDestinyTooLowDoesNotEarnIt() {
        var scn = FathersPlaceDuelHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        FathersPlaceDuelHarness.lukeWinsButDoesNotCross(scn);

        awards.AssertNobodyEarned(ID);
    }
}
