package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 23
 * Type: Character
 * Subtype: Imperial
 * Title: JS-1975
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * Printed without the Endor icon.
 */
public class Card223_015o extends Card223_015 {
    public Card223_015o() {
        super();
        removeIcon(Icon.ENDOR);
        setTextState(new TextState("223_15", "Printed",
                "PC card image, Virtual Set 23 (20 July 2024)",
                LocalDate.of(2024, 7, 20), LocalDate.of(2024, 12, 30)));
    }
}
