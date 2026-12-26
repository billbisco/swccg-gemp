package com.gempukku.swccgo.logic.senatebattle;

import java.util.Locale;

/** For or against a motion. */
public enum Position {
    FOR, AGAINST;

    public Position opposite() {
        return this == FOR ? AGAINST : FOR;
    }

    /** "for" or "against". */
    public String getId() {
        return name().toLowerCase(Locale.ROOT);
    }
}
