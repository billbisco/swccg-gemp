package com.gempukku.swccgo.achievements;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The notice plays once, and again for a tournament or league game. Bill, 9 December 2026. */
public class AchievementAnnounceTests {
    @Test
    public void firstEarnShowsTheNotice() {
        assertTrue(AchievementAnnounce.announce(false, false, false));
        assertTrue(AchievementAnnounce.announce(false, true, false));
    }

    @Test
    public void laterHallGameStaysQuiet() {
        assertFalse(AchievementAnnounce.announce(true, false, false));
    }

    @Test
    public void tournamentOrLeagueShowsItAgain() {
        assertTrue(AchievementAnnounce.announce(true, true, false));
    }

    @Test
    public void secondTimeInTheSameGameStaysQuiet() {
        assertFalse(AchievementAnnounce.announce(false, false, true));
        assertFalse(AchievementAnnounce.announce(false, true, true));
        assertFalse(AchievementAnnounce.announce(true, true, true));
    }
}
