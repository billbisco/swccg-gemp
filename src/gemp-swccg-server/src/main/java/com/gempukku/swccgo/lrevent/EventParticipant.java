package com.gempukku.swccgo.lrevent;

/**
 * A seat in an event. {@code playerId} is the account sitting there, or null while the
 * name is only a placeholder. {@code tier} is unused by these two leagues.
 */
public record EventParticipant(
        int id,
        int eventId,
        Integer playerId,
        String label,
        ParticipantStatus status,
        String tier,
        long joinedAt,
        Long withdrawnAt,
        String notes) {
}
