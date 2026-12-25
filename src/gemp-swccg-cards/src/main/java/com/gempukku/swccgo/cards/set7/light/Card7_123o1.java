package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Special Edition
 * Type: Location
 * Subtype: System
 * Title: Rendezvous Point
 * Text state: o1 (PC-E1; docs/legacy-versions.md "Text states")
 * <p>
 * The errata slip prints the planet icon where the card prints the space icon; played as printed.
 */
public class Card7_123o1 extends Card7_123 {
    public Card7_123o1() {
        super();
        removeIcon(Icon.SPACE);
        addIcons(Icon.PLANET);
        setTextState(new TextState("7_123", "PC-E1",
                "Players Committee errata slip of 16 April 2013",
                LocalDate.of(2013, 4, 16), LocalDate.of(2017, 5, 31)));
    }
}
