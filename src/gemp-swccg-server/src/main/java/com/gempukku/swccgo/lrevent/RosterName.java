package com.gempukku.swccgo.lrevent;

/** A roster line. {@code accountId} is null when the name is only a placeholder. */
public record RosterName(Integer accountId, String label) {
    public RosterName {
        if (label != null)
            label = label.trim();
        if ((label == null || label.isEmpty()) && accountId == null)
            throw new IllegalArgumentException("Name the seat");
    }
}
