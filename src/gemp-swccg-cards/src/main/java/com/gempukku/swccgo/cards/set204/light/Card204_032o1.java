package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 4
 * Text state: 204_32o1 (docs/legacy-versions.md "Text states")
 * <p>
 * Old Allies with the errata of 17 September 2019 (Harc Seff added): this side plays as 204_32o2.
 */
public class Card204_032o1 extends Card204_032o2 {
    public Card204_032o1() {
        super();
        setTextState(new TextState("204_32", "PC-E1",
                "PC errata sheet Fall 2019 (17 September 2019): 0 side only",
                LocalDate.of(2019, 9, 17), LocalDate.of(2019, 12, 6)));
    }
}
