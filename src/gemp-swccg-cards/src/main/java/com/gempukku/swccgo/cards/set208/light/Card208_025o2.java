package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 8
 * Text state: 208_25o2 (docs/legacy-versions.md "Text states")
 * <p>
 * He Is The Chosen One, December 2022 to June 2023: this side has the current words.
 */
public class Card208_025o2 extends Card208_025 {
    public Card208_025o2() {
        super();
        setTextState(new TextState("208_25", "PC-E5",
                "PC card image, 12 December 2022: 0 side only",
                LocalDate.of(2022, 12, 12), LocalDate.of(2023, 6, 18)));
    }
}
