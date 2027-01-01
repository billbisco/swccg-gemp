package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Vine Snake
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed it attaches to any character, droids included. The Players Committee changed it to a non-droid
 * character (the current card, Card4_113).
 */
public class Card4_113o extends Card4_113d {
    public Card4_113o() {
        super();
        setGameText("Habitat: planet sites (except Hoth). Attacks by attaching to character. X = 0. Every move phase, draw destiny; each time destiny > ability, add 1 to X. Character is power -X (eaten if power = 0).");
        setTextState(new TextState("4_113", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(2002, 1, 29)));
    }
}
