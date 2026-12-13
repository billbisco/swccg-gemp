package com.gempukku.swccgo.lrevent;

/** Who changed an event, and the before and after values. */
public record EventAudit(
        int id,
        int eventId,
        String actor,
        long at,
        String action,
        String beforeJson,
        String afterJson,
        Integer seatId,
        String note) {

    /** A row that is not about one seat. */
    public EventAudit(int id, int eventId, String actor, long at, String action, String beforeJson, String afterJson) {
        this(id, eventId, actor, at, action, beforeJson, afterJson, null, null);
    }
}
