package com.gempukku.swccgo.senatebattle;

import com.gempukku.swccgo.common.ApplicationConfiguration;

/**
 * Whether Senate Politics can be played by the printed rules on this server: on trial where test accounts are on (the Test
 * server) or with {@code senate.printed.enabled=true}.
 */
public final class PrintedRules {
    private static volatile Boolean _forTests;

    private PrintedRules() {
    }

    public static boolean enabled() {
        Boolean forTests = _forTests;
        return forTests != null ? forTests : isTrue("testAccounts.enabled") || isTrue("senate.printed.enabled");
    }

    private static boolean isTrue(String property) {
        String value = ApplicationConfiguration.getProperty(property);
        return value != null && Boolean.parseBoolean(value.trim());
    }

    /** Tests only: on, off, or null to read the configuration again. */
    public static void setForTests(Boolean enabled) {
        _forTests = enabled;
    }
}
