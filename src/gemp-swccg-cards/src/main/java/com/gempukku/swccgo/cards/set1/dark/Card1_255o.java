package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Type: Interrupt
 * Subtype: Lost
 * Title: Limited Resources
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * Printed without a uniqueness dot. The errata made it unique (•).
 */
public class Card1_255o extends Card1_255 {
    public Card1_255o() {
        super();
        setUniqueness(Uniqueness.UNRESTRICTED);
        setTextState(new TextState("1_255", "Printed",
                "Premiere printing (Decipher, December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }
}
