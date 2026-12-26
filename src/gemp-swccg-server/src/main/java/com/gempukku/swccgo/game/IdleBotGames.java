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
}
