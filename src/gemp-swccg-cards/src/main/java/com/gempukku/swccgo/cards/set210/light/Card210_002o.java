package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 10
 * Type: Interrupt
 * Subtype: Lost
 * Title: Ambush (V)
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * Printed without the Episode I icon.
 */
public class Card210_002o extends Card210_002 {
    public Card210_002o() {
        super();
        removeIcon(Icon.EPISODE_I);
        setTextState(new TextState("210_2", "Printed",
                "PC card image, Virtual Set 10 (8 January 2019)",
                LocalDate.of(2019, 1, 8), LocalDate.of(2020, 3, 22)));
    }
}
