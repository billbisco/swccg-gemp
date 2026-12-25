package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Type: Location
 * Subtype: Site
 * Title: Hoth: Echo Med Lab
 * Text state: o1 (PC-E1; docs/legacy-versions.md "Text states")
 * <p>
 * The errata slip prints the Force icon on the Dark Side of the location instead of the Light Side; played as printed.
 */
public class Card3_060o1 extends Card3_060 {
    public Card3_060o1() {
        super();
        removeIcon(Icon.LIGHT_FORCE);
        addIcon(Icon.DARK_FORCE, 1);
        setTextState(new TextState("3_60", "PC-E1",
                "Players Committee errata slip of 31 May 2017",
                LocalDate.of(2017, 5, 31), LocalDate.of(2018, 7, 8)));
    }
}
