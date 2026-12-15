package com.gempukku.swccgo.achievements.duels;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * More Powerful Than You Can Imagine (more-powerful-than-you-can-imagine), Duels and Lightsaber Combat, 1 point.
 * Catalog wording: "Your Obi-Wan loses an Epic Duel."
 */
public class Achievement_more_powerful_than_you_can_imagine_Tests {
    private static final String ID = "more-powerful-than-you-can-imagine";

    @Test
    public void MorePowerfulCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("More Powerful Than You Can Imagine", row.name());
        assertEquals("Your Obi-Wan loses an Epic Duel.", row.description());
        assertEquals(1, row.points());
        assertEquals("Duels and Lightsaber Combat", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ObiWanLosingAnEpicDuelEarnsItForLightSideOnly() {
        var scn = CircleEpicDuelHarness.ready(false);
        var awards = AchievementRecorder.attach(scn);

        CircleEpicDuelHarness.obiLoses(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void VaderLosingAnEpicDuelDoesNotEarnIt() {
        var scn = CircleEpicDuelHarness.ready(true);
        var awards = AchievementRecorder.attach(scn);

        CircleEpicDuelHarness.vaderLoses(scn);

        awards.AssertNobodyEarned(ID);
    }
}
