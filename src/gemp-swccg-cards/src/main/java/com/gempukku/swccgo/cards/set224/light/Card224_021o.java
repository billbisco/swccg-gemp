package com.gempukku.swccgo.cards.set224.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;

import java.time.LocalDate;

/**
 * Set: Set 24
 * Type: Starship
 * Subtype: Starfighter
 * Title: Starspeeder 3000
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * Unique (•) as first published: only one StarSpeeder 3000 may be on table.
 */
public class Card224_021o extends Card224_021 {
    public Card224_021o() {
        super();
        setUniqueness(Uniqueness.UNIQUE);
        setTextState(new TextState("224_21", "Printed",
                "PC card image, Virtual Set 24 (26 December 2024)",
                LocalDate.of(2024, 12, 26), LocalDate.of(2024, 12, 30)));
    }
}
