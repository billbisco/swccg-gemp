package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Type: Interrupt
 * Subtype: Used
 * Title: Spaceport Speeders
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * Printed without uniqueness dots: a deck may hold any number of copies. The errata made it restricted to three (•••).
 */
public class Card1_112o extends Card1_112 {
    public Card1_112o() {
        super();
        setUniqueness(Uniqueness.UNRESTRICTED);
        setTextState(new TextState("1_112", "Printed",
                "Premiere printing (Decipher, December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2002, 1, 29)));
    }
}
