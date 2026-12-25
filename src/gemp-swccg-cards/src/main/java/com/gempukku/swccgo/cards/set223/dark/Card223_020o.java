package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;

import java.time.LocalDate;

/**
 * Set: Set 23
 * Type: Interrupt
 * Subtype: Used Or Lost
 * Title: Physical Choke (V)
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * Unique (•) as first published.
 */
public class Card223_020o extends Card223_020 {
    public Card223_020o() {
        super();
        setUniqueness(Uniqueness.UNIQUE);
        setTextState(new TextState("223_20", "Printed",
                "PC card image, Virtual Set 23 (20 July 2024)",
                LocalDate.of(2024, 7, 20), LocalDate.of(2024, 7, 23)));
    }
}
