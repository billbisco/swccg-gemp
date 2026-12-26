package com.gempukku.swccgo.logic.senatebattle;

import java.util.Locale;

/** Where a senator stands on the motion of the day. */
public enum Standing {
    /** Agrees with its side: politics +2. */
    MESSAGE,
    /** Disagrees with its side: crosses the floor at the roll call unless whipped. */
    TORN,
    PLAIN;

    /** "message", "torn" or "plain". */
    public String getId() {
        return name().toLowerCase(Locale.ROOT);
    }
}
