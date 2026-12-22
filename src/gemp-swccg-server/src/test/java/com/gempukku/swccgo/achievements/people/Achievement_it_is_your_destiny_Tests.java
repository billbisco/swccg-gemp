package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.achievements.duels.FathersPlaceDuelHarness;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * It Is Your Destiny (it-is-your-destiny), People, 10 points, Dark Side.
 * Catalog wording: "An opponent's Luke is crossed to the Dark Side."
 * <p>
 * Any crossing counts (Bill, 21 Dec 2026; it was Epic Duels only), like NOOOOOOOOOOOO!: also Take Your Father's Place.
 */
public class Achievement_it_is_your_destiny_Tests {
    private static final String ID = "it-is-your-destiny";

    @Test
    public void ItIsYourDestinyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("It Is Your Destiny", row.name());
        assertEquals("An opponent's Luke is crossed to the Dark Side.", row.description());
        assertEquals(10, row.points());
        assertEquals("Jedi & Sith", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void LukeCrossedInAnEpicDuelEarnsItForDarkSideOnly() {
        var scn = EpicDuelHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        EpicDuelHarness.lukeLoses(scn, true);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LukeLostInsteadOfCrossedDoesNotEarnIt() {
        var scn = EpicDuelHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        EpicDuelHarness.lukeLoses(scn, false);

        awards.AssertNobodyEarned(ID);
    }

    /** Luke crossed by Take Your Father's Place: Dark earns it, before the game ends; Light earns NOOOOOOOOOOOO!. */
    @Test
    public void LukeCrossedByTakeYourFathersPlaceEarnsItForDarkBeforeTheGameEnds() {
        var scn = FathersPlaceDuelHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        FathersPlaceDuelHarness.lukeWinsAndCrosses(scn);

        awards.AssertEarnedBeforeGameEnded(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, "noooooooooooo");
    }

    @Test
    public void TakeYourFathersPlaceDestinyTooLowDoesNotEarnIt() {
        var scn = FathersPlaceDuelHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        FathersPlaceDuelHarness.lukeWinsButDoesNotCross(scn);

        awards.AssertNobodyEarned(ID);
    }
}
