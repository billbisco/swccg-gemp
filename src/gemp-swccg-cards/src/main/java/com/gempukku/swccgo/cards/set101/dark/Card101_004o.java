package com.gempukku.swccgo.cards.set101.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Premium (Premiere Introductory Two Player Game)
 * Type: Location
 * Subtype: Site
 * Title: Death Star: Docking Control Room 327
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * Printed without a Scomp link icon on either side.
 */
public class Card101_004o extends Card101_004 {
    public Card101_004o() {
        super();
        removeIcon(Icon.SCOMP_LINK);
        setTextState(new TextState("101_4", "Printed",
                "Premiere Introductory Two-Player Game printing (Decipher, February 1996)",
                LocalDate.of(1996, 2, 1), LocalDate.of(1998, 11, 1)));
    }
}
