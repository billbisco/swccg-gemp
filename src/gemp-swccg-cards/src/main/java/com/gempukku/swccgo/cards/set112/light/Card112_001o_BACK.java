package com.gempukku.swccgo.cards.set112.light;

import com.gempukku.swccgo.common.TextState;
import java.time.LocalDate;

/**
 * Set: Premium (Jabba's Palace Sealed Deck)
 * Type: Objective
 * Title: Agents In The Court / No Love For The Empire
 * Text state: o (as printed, 25 October 2000; docs/legacy-versions.md "Text states")
 * <p>
 * The 7 side of 112_1o: flipping 112_1o loads 112_1o_BACK. The same words as the current card.
 */
public class Card112_001o_BACK extends Card112_001_BACK {
    public Card112_001o_BACK() {
        super();
        setTextState(new TextState("112_1_BACK", "Printed",
                "Jabba's Palace Sealed Deck printing (Decipher, October 2000)",
                LocalDate.of(2000, 10, 25), LocalDate.of(2022, 11, 12)));
    }
}
