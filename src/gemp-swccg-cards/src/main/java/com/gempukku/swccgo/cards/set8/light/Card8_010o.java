package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Endor
 * Title: Endor Scout Trooper
 * Text state: o (as printed, 30 June 1999; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[Endor Scout Trooper]] (Decipher archive scan); the current text is [[Endor Scout
 * Trooper (PC Errata)]]. The PC errata reworded the card without changing how GEMP plays it, so this state reuses the
 * current card's game text code and differs only in its text and text-state information. Superseded by the Players
 * Committee rules post 1322117 (25 November 2020).
 */
public class Card8_010o extends Card8_010 {
    public Card8_010o() {
        super();
        setGameText("Power -1 while not on Endor. While Endor Scout Trooper is on Endor, Lieutenant Page and each of your Rebel scouts of ability < 3 at same and adjacent exterior sites are immune to attrition < 2.");
        setTextState(new TextState("8_10", "Printed",
                "Endor printing (Decipher, 30 June 1999)",
                LocalDate.of(1999, 6, 30), LocalDate.of(2020, 11, 25)));
    }
}
