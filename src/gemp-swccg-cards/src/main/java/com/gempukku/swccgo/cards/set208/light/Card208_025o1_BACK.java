package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 8
 * Text state: 208_25o1_BACK (docs/legacy-versions.md "Text states")
 * <p>
 * He Will Bring Balance in 2021: unchanged from the first printing.
 */
public class Card208_025o1_BACK extends Card208_025o_BACK {
    public Card208_025o1_BACK() {
        super();
        setTextState(new TextState("208_25_BACK", "PC-E1",
                "PC errata sheet Spring 2021 (14 March 2021): 0 side only",
                LocalDate.of(2021, 3, 14), LocalDate.of(2022, 12, 12)));
    }
}
