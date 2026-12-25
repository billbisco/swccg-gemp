package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 16
 * Type: Interrupt
 * Subtype: Used
 * Title: Wookiee Guide (V)
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * Printed without the Endor icon.
 */
public class Card216_045o extends Card216_045 {
    public Card216_045o() {
        super();
        removeIcon(Icon.ENDOR);
        setTextState(new TextState("216_45", "Printed",
                "PC card image, Virtual Set 16 (3 September 2021)",
                LocalDate.of(2021, 9, 3), LocalDate.of(2022, 6, 1)));
    }
}
