package com.gempukku.swccgo.lrevent;

/**
 * One used extension token (swccg-guild/work#1432). Tokens are counted from these rows,
 * never from audit text. {@code seatId} is the seat in {@code eventId} that spent it.
 */
public record ExtensionToken(
        int id,
        int eventId,
        int seatId,
        int pairingId,
        long at,
        String actor) {
}
