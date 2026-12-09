package com.gempukku.swccgo.lrevent;

/** One long-running tournament. {@code tdList} is a JSON array of player names. */
public record LongRunningEvent(
        int id,
        String name,
        String description,
        EventStatus status,
        String scoringConfig,
        String tdList) {
}
