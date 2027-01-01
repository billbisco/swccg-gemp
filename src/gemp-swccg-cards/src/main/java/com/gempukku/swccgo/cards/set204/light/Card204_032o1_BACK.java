package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 4
 * Text state: 204_32o1_BACK (docs/legacy-versions.md "Text states")
 * <p>
 * We Need Your Help in September 2019: unchanged from the first printing.
 * Superseded by the Players Committee errata sheet (8 December 2019).
 */
public class Card204_032o1_BACK extends Card204_032o_BACK {
    public Card204_032o1_BACK() {
        super();
        setTextState(new TextState("204_32_BACK", "PC-E1",
                "PC errata sheet Fall 2019 (official text as of 9 September 2019): 0 side only",
                LocalDate.of(2019, 9, 9), LocalDate.of(2019, 12, 8)));
    }
}
