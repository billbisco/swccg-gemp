package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Jabba's Palace
 * Type: Character
 * Subtype: Droid
 * Title: Artoo
 * Text state: o1 (PC-E1; docs/legacy-versions.md "Text states")
 * <p>
 * The errata slip prints a pilot icon beside the game text (no other version does); played as printed: Artoo is a pilot.
 */
public class Card6_003o1 extends Card6_003 {
    public Card6_003o1() {
        super();
        addIcons(Icon.PILOT);
        setTextState(new TextState("6_3", "PC-E1",
                "Players Committee errata slip of 16 April 2013",
                LocalDate.of(2013, 4, 16), LocalDate.of(2017, 5, 31)));
    }
}
