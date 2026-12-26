package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Reflections III
 * Type: Defensive Shield
 * Title: A Tragedy Has Occurred
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * Printed without the grabber icon: cards that name a 'grabber' do not see it.
 * Superseded by the Players Committee "Decipher Errata" sheet (PDF made on 16 April 2013).
 */
public class Card13_003o extends Card13_003 {
    public Card13_003o() {
        super();
        removeIcon(Icon.GRABBER);
        setTextState(new TextState("13_3", "Printed",
                "Reflections III printing (Decipher, October 2001)",
                LocalDate.of(2001, 10, 31), LocalDate.of(2013, 4, 16)));
    }
}
