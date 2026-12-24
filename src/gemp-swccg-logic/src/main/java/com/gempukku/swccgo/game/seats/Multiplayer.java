package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.common.ApplicationConfiguration;

/**
 * Whether this server lets players make games with more than two seats (docs/multiplayer.md). On where test accounts
 * are on (the Test server) or with {@code multiplayer.enabled=true}; off everywhere else. Read once per server start.
 */
public final class Multiplayer {
    /** What a player is told when they ask for more than two seats on a server that has them switched off. */
    public static final String OFF_MESSAGE = "Games for more than two players are not open on this server yet.";

    private static volatile Boolean _enabled;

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

    private static boolean isTrue(String property) {
        String value = ApplicationConfiguration.getProperty(property);
        return value != null && Boolean.parseBoolean(value.trim());
    }

    /** Tests only: on, off, or null to read the configuration again. */
    public static void setForTests(Boolean enabled) {
        _enabled = enabled;
    }
}
