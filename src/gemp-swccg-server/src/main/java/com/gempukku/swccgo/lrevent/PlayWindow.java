package com.gempukku.swccgo.lrevent;

/** A scheduled week opens two Mondays early and closes at the end of that week. */
public final class PlayWindow {
    public static final long WEEK_MS = 7L * 24 * 60 * 60 * 1000;
    public static final long EARLY_MS = 2 * WEEK_MS;

    private PlayWindow() {
    }

    public static long opens(long windowStart) {
        return windowStart - EARLY_MS;
    }

    public static boolean allows(long windowStart, long windowEnd, long now) {
        return now >= opens(windowStart) && now <= windowEnd;
    }
}
