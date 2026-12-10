package com.gempukku.swccgo.lrevent;

/** Who changed an event, and the before and after values. */
public record EventAudit(
        int id,
        int eventId,
        String actor,
        long at,
        String action,
        String beforeJson,
        String afterJson) {
}
