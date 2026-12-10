package com.gempukku.swccgo.lrevent;

/** One scheduled game. A void pairing stays in the table. */
public record EventPairing(
        int id,
        int eventId,
        int legId,
        int playerA,
        int playerB,
        long windowStart,
        long windowEnd,
        PairingState state,
        String gameId,
        Integer winnerId,
        RecordedBy recordedBy,
        String reason,
        Integer lightPlayerId) {
}
