package com.gempukku.swccgo.achievements;

import com.gempukku.swccgo.common.ApplicationConfiguration;

/**
 * Server-wide on/off for achievements: {@code achievements.enabled} in gemp-swccg.properties,
 * set by the {@code GEMP_ACHIEVEMENTS} environment variable. On unless set to false.
 * <p>
 * Off means no watcher is put on new games: the engine skips every achievement hook (one null check per
 * effect result), nothing is announced and nothing is stored. Games already running keep their watcher.
 * Headless bot-vs-bot games (AI training) never get a watcher, whatever this says.
 */
public final class AchievementSwitch {
    private static volatile Boolean _override;
    private static volatile Boolean _configured;

    private AchievementSwitch() {
    }

    public static boolean enabled() {
        Boolean override = _override;
        if (override != null)
            return override;
        Boolean configured = _configured;
        if (configured == null) {
            String value;
            try {
                value = ApplicationConfiguration.getProperty("achievements.enabled");
            } catch (RuntimeException ex) {
                value = null;
            }
            configured = parse(value);
            _configured = configured;
        }
        return configured;
    }

    /** Missing, blank or anything but "false" is on. */
    static boolean parse(String value) {
        return value == null || value.isBlank() || !"false".equalsIgnoreCase(value.trim());
    }

    /** Tests and admin tools: force on or off; null goes back to the config file. */
    public static void override(Boolean enabled) {
        _override = enabled;
    }
}
