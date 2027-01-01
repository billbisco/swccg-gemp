package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;

import java.time.LocalDate;

/**
 * Set: Set 25
 * Type: Interrupt
 * Subtype: Lost or Starting
 * Title: You Will Go To The Dagobah System (V)
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * Unique (•) as first published.
 */
public class Card225_059o extends Card225_059 {
    public Card225_059o() {
        super();
        setUniqueness(Uniqueness.UNIQUE);
        setTextState(new TextState("225_59", "Printed",
                "PC card image, Virtual Set 25 (7 August 2025)",
                LocalDate.of(2025, 8, 7), LocalDate.of(2025, 8, 10)));
    }
}
