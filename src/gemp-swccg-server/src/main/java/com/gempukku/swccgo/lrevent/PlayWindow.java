package com.gempukku.swccgo.lrevent;

/**
 * A scheduled game is played in its own week: it opens on that week's Monday and closes at the end of it.
 * A player's token can move it one week earlier or one week later, inside its format's dates
 * (TimeWorm, Discord #players-championship, 19 Dec 2026: "You can use a token to play early by 1 week
 * for scheduling conflicts but it still needs to be within the dates").
 */
public final class PlayWindow {
    public static final long WEEK_MS = 7L * 24 * 60 * 60 * 1000;

    private PlayWindow() {
    }

    /** The first moment the game can be played: its window's start (no early window). */
    public static long opens(long windowStart) {
        return windowStart;
    }

    public static boolean allows(long windowStart, long windowEnd, long now) {
        return now >= opens(windowStart) && now <= windowEnd;
    }
}
