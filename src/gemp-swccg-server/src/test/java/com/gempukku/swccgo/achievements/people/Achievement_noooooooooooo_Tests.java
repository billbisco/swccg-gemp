package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * NOOOOOOOOOOOO! (noooooooooooo), People, 3 points, Light Side.
 * Catalog wording: "Your Luke is crossed to the Dark Side in an Epic Duel."
 */
public class Achievement_noooooooooooo_Tests {
    private static final String ID = "noooooooooooo";

    @Test
    public void NooooooooooooCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("NOOOOOOOOOOOO!", row.name());
        assertEquals("Your Luke is crossed to the Dark Side in an Epic Duel.", row.description());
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
}
