package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.common.ApplicationConfiguration;

/**
 * Whether this server lets players make games with more than two seats (docs/multiplayer.md). On where test accounts
 * are on (the Test server) or with {@code multiplayer.enabled=true}; off everywhere else. Read once per server start.
 */
public final class Multiplayer {
    /** What a player is told when they ask for more than two seats on a server that has them switched off. */
    public static final String OFF_MESSAGE = "Games for more than two players are not open on this server yet.";

    private static final int DEFAULT_MAX_SEATS = 24;

    private static volatile Boolean _enabled;
    private static volatile Integer _maxSeats;

    private Multiplayer() {
    }

    public static boolean enabled() {
        Boolean enabled = _enabled;
        if (enabled == null) {
            enabled = isTrue("testAccounts.enabled") || isTrue("multiplayer.enabled");
            _enabled = enabled;
        }
        return enabled;
    }

    /**
     * How many seats all games for more than two players in memory may have together ({@code multiplayer.maxSeats}): 24
     * is three games for 8 or six for 4. A finished game counts until it is removed. Measured costs are in
     * docs/multiplayer-bots.md; a server that runs out of memory stops every game on it.
     */
    public static int getMaxSeats() {
        Integer most = _maxSeats;
        if (most == null) {
            String value = ApplicationConfiguration.getProperty("multiplayer.maxSeats");
            most = value != null && value.trim().matches("[0-9]{1,3}") ? Integer.valueOf(value.trim()) : DEFAULT_MAX_SEATS;
            _maxSeats = most;
        }
        return most;
    }

    private static boolean isTrue(String property) {
        String value = ApplicationConfiguration.getProperty(property);
        return value != null && Boolean.parseBoolean(value.trim());
    }

    /** Tests only: on, off, or null to read the configuration again. */
    public static void setForTests(Boolean enabled) {
        _enabled = enabled;
    }
}
