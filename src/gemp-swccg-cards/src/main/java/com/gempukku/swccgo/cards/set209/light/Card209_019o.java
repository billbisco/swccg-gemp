package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;

import java.time.LocalDate;

/**
 * Set: Set 9
 * Type: Interrupt
 * Subtype: Used Or Lost
 * Title: Effective Repairs & Starship Levitation
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * Both halves are unique (•).
 */
public class Card209_019o extends Card209_019 {
    public Card209_019o() {
        super();
        setUniqueness(Uniqueness.UNIQUE);
        setTextState(new TextState("209_19", "Printed",
                "PC card image uploaded by 8 July 2018; Virtual Set 9 released 6 July 2018",
                LocalDate.of(2018, 7, 6), LocalDate.of(2022, 12, 12)));
    }
}
