package com.gempukku.swccgo.game;

import com.gempukku.swccgo.common.ApplicationConfiguration;

import java.util.function.Function;

/**
 * After how many minutes a game against bots that all its people have left is taken off the server
 * ({@code botGames.closeIdleMinutes}, docs/idle-tables.md). 0 is never: the game waits for its player, as on Play. "auto" is
 * {@link #TEST_SERVER_MINUTES} on a server with test accounts and never elsewhere.
 */
public final class IdleBotGames {
    static final int TEST_SERVER_MINUTES = 10;
    static final int MINI_GAME_MINUTES = 15;

    private IdleBotGames() {
    }

    public static int closeAfterMinutes() {
        return closeAfterMinutes(ApplicationConfiguration::getProperty);
    }

    /** Anything that is not a number is "auto". */
    static int closeAfterMinutes(Function<String, String> properties) {
        String value = properties.apply("botGames.closeIdleMinutes");
        try {
            return Math.max(0, Integer.parseInt(value == null ? "" : value.trim()));
        } catch (NumberFormatException exp) {
            String testAccounts = properties.apply("testAccounts.enabled");
            return testAccounts != null && "true".equalsIgnoreCase(testAccounts.trim()) ? TEST_SERVER_MINUTES : 0;
        }
    }

    /**
     * After how many minutes a mini-game against the computer whose player has gone is lost
     * ({@code miniGames.closeIdleMinutes}): {@link #MINI_GAME_MINUTES}, but never later than other games against bots are
     * called off, so that it ends as a loss everywhere. 0 is never.
     */
    public static int closeMiniGamesAfterMinutes() {
        return closeMiniGamesAfterMinutes(ApplicationConfiguration::getProperty);
    }

    static int closeMiniGamesAfterMinutes(Function<String, String> properties) {
        int minutes = MINI_GAME_MINUTES;
        try {
            String value = properties.apply("miniGames.closeIdleMinutes");
            minutes = Math.max(0, Integer.parseInt(value == null ? "" : value.trim()));
        } catch (NumberFormatException exp) {
            // as shipped
        }
        int others = closeAfterMinutes(properties);
        return minutes > 0 && others > 0 ? Math.min(minutes, others) : minutes;
    }
}
