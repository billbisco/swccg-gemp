package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Reflections III
 * Type: Interrupt
 * Subtype: Lost
 * Title: Desperate Times
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * Printed with the Episode I icon, which Decipher's Glossary Supplement (29 January 2002, page 3) took off the card.
 */
public class Card13_013o extends Card13_013 {
    public Card13_013o() {
        super();
        addIcon(Icon.EPISODE_I);
        setTextState(new TextState("13_13", "Printed",
                "Reflections III printing (Decipher, October 2001)",
                LocalDate.of(2001, 10, 31), LocalDate.of(2002, 1, 29)));
    }
}
