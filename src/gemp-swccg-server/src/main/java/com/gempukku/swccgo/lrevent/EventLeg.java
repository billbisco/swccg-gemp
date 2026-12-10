package com.gempukku.swccgo.lrevent;

/** One format inside an event, with the game setup and the week it is played. */
public record EventLeg(
        int id,
        int eventId,
        int order,
        String formatCode,
        String gameSetup,
        long windowStart,
        long windowEnd) {
}
