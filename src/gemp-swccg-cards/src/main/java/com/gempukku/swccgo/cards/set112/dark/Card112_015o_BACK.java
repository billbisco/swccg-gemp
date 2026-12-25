package com.gempukku.swccgo.cards.set112.dark;

import com.gempukku.swccgo.common.TextState;
import java.time.LocalDate;

/**
 * Set: Premium (Jabba's Palace Sealed Deck)
 * Type: Objective
 * Title: My Kind Of Scum / Fearless And Inventive
 * Text state: o (as printed, 25 October 2000; docs/legacy-versions.md "Text states")
 * <p>
 * The 7 side of 112_15o: flipping 112_15o loads 112_15o_BACK. The same words as the current card.
 */
public class Card112_015o_BACK extends Card112_015_BACK {
    public Card112_015o_BACK() {
        super();
        setTextState(new TextState("112_15_BACK", "Printed",
                "Jabba's Palace Sealed Deck printing (Decipher, October 2000)",
                LocalDate.of(2000, 10, 25), LocalDate.of(2024, 10, 15)));
    }
}
