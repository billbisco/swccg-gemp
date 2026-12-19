package com.gempukku.swccgo.lrevent;

/**
 * Who changed an event, and the before and after values. A director's change to a game carries the
 * pairing it changed and the director's reason in {@code note} (swccg-guild/work#1431 R2, #1433 R3).
 */
public record EventAudit(
        int id,
        int eventId,
        String actor,
        long at,
        String action,
        String beforeJson,
        String afterJson,
        Integer seatId,
        String note,
        Integer pairingId) {

    /** A row about one seat, or about the event. */
    public EventAudit(int id, int eventId, String actor, long at, String action, String beforeJson, String afterJson,
                      Integer seatId, String note) {
        this(id, eventId, actor, at, action, beforeJson, afterJson, seatId, note, null);
    }

    /** A row that is not about one seat. */
    public EventAudit(int id, int eventId, String actor, long at, String action, String beforeJson, String afterJson) {
        this(id, eventId, actor, at, action, beforeJson, afterJson, null, null, null);
    }
}
