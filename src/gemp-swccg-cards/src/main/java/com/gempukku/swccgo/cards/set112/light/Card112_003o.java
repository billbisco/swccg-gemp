package com.gempukku.swccgo.cards.set112.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Premium (Jabba's Palace Sealed Deck)
 * Type: Character
 * Subtype: Alien
 * Title: Lando With Vibro-Ax
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * Printed without the permanent weapon icon; the game text still gives Lando the permanent vibro-ax.
 */
public class Card112_003o extends Card112_003 {
    public Card112_003o() {
        super();
        removeIcon(Icon.PERMANENT_WEAPON);
        setTextState(new TextState("112_3", "Printed",
                "Jabba's Palace Sealed Deck printing (Decipher, October 2000)",
                LocalDate.of(2000, 10, 25), LocalDate.of(2001, 5, 30)));
    }
}
