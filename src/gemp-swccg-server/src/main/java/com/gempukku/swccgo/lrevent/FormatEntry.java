package com.gempukku.swccgo.lrevent;

/** A Challenger player in one format. Leaving the format does not delete the row. */
public record FormatEntry(int id, int eventId, int legId, int playerId, ParticipantStatus status) {
}
