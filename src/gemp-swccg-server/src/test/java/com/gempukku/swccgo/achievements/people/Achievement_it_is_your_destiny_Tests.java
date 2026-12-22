package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.achievements.duels.FathersPlaceDuelHarness;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * It Is Your Destiny (it-is-your-destiny), People, 10 points, Dark Side.
 * Catalog wording: "An opponent's Luke loses an Epic Duel and is crossed to the Dark Side."
 */
public class Achievement_it_is_your_destiny_Tests {
    private static final String ID = "it-is-your-destiny";

    @Test
    public void ItIsYourDestinyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("It Is Your Destiny", row.name());
        assertEquals("An opponent's Luke loses an Epic Duel and is crossed to the Dark Side.", row.description());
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

    /** Its wording keeps the Epic Duel: Luke crossed by Take Your Father's Place earns NOOOOOOOOOOOO! only. */
    @Test
    public void LukeCrossedByTakeYourFathersPlaceDoesNotEarnIt() {
        var scn = FathersPlaceDuelHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        FathersPlaceDuelHarness.lukeWinsAndCrosses(scn);

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, "noooooooooooo");
    }
}
