package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Reflections III
 * Type: Defensive Shield
 * Title: Do They Have A Code Clearance?
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * Printed without the grabber icon: cards that name a 'grabber' do not see it.
 */
public class Card13_066o extends Card13_066 {
    public Card13_066o() {
        super();
        removeIcon(Icon.GRABBER);
        setTextState(new TextState("13_66", "Printed",
                "Reflections III printing (Decipher, October 2001)",
                LocalDate.of(2001, 10, 31), LocalDate.of(2013, 4, 16)));
    }
}
