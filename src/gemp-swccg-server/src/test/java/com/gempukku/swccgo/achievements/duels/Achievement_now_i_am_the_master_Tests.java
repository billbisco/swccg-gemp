package com.gempukku.swccgo.achievements.duels;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Now I Am the Master (now-i-am-the-master), Duels and Lightsaber Combat, 3 points.
 * Catalog wording: "You win an Epic Duel against Obi-Wan."
 */
public class Achievement_now_i_am_the_master_Tests {
    private static final String ID = "now-i-am-the-master";

    @Test
    public void NowIAmTheMasterCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Now I Am the Master", row.name());
        assertEquals("You win an Epic Duel against Obi-Wan.", row.description());
        assertEquals(3, row.points());
        assertEquals("Duels and Lightsaber Combat", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void WinningAnEpicDuelAgainstObiWanEarnsItForDarkSideOnly() {
        var scn = CircleEpicDuelHarness.ready(false);
        var awards = AchievementRecorder.attach(scn);

        CircleEpicDuelHarness.obiLoses(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void VaderLosingAnEpicDuelDoesNotEarnIt() {
        var scn = CircleEpicDuelHarness.ready(true);
        var awards = AchievementRecorder.attach(scn);

        CircleEpicDuelHarness.vaderLoses(scn);

        awards.AssertNobodyEarned(ID);
    }
}
