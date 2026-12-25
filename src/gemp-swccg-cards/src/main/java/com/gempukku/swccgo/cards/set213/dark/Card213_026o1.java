package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 13
 * Type: Location
 * Subtype: Site
 * Title: First Light: Dryden's Study
 * Text state: o1 (PC-E1; docs/legacy-versions.md "Text states")
 * <p>
 * The image of 2 January 2023 prints one Light Side Force icon; three days later it was gone again.
 */
public class Card213_026o1 extends Card213_026 {
    public Card213_026o1() {
        super();
        addIcon(Icon.LIGHT_FORCE, 1);
        setTextState(new TextState("213_26", "PC-E1",
                "PC card image, 2 January 2023",
                LocalDate.of(2023, 1, 2), LocalDate.of(2023, 1, 5)));
    }
}
