package com.gempukku.swccgo.lrevent;

/** A player in an event. {@code tier} is unused by these two leagues. Null withdrawnAt means they are still in. */
public record EventParticipant(
        int id,
        int eventId,
        int playerId,
        ParticipantStatus status,
        String tier,
        long joinedAt,
        Long withdrawnAt,
        String notes) {
}
