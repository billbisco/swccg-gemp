package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Red 2
 * Text state: o (as printed, 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[Red 2]] (Decipher archive scan); superseded by the Players Committee errata, wiki [[Red 2 (PC Errata)]].
 * The printed wording plays the same as the current text in GEMP, so this state reuses the bare card's game text
 * code (Card2_070) and differs only in its game text and text-state information.
 * The errata: Players Committee rules post 1104241 (12 March 2017).
 */
public class Card2_070o extends Card2_070 {
    public Card2_070o() {
        super();
        removeIcon(Icon.NAV_COMPUTER);
        setGameText("May add 1 pilot and 1 astromech. Immune to attrition < 3 if Wedge piloting. Must have pilot aboard to use power, maneuver or hyperspeed.");
        setTextState(new TextState("2_70", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(2017, 3, 12)));
    }
}
