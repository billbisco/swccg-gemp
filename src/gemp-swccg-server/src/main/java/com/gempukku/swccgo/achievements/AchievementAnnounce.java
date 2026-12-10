package com.gempukku.swccgo.achievements;

/**
 * When an earn shows a notice. A quiet earn is still stored.
 * Bill, 9 December 2026.
 */
public final class AchievementAnnounce {
    private AchievementAnnounce() {
    }

    /**
     * @param alreadyOwned    the account already has this achievement from an earlier game
     * @param eventGame       this game is a tournament or a league
     * @param alreadyThisGame this achievement was already earned earlier in this game
     */
    public static boolean announce(boolean alreadyOwned, boolean eventGame, boolean alreadyThisGame) {
        if (alreadyThisGame)
            return false;
        if (!alreadyOwned)
            return true;
        return eventGame;
    }
}
