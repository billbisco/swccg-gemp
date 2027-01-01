package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 10
 * Type: Starship
 * Subtype: Capital
 * Title: Jabba's Space Cruiser (V)
 * Text state: o (Printed, 7 January 2019; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed the alien leader is deployed aboard for free (PC-E1, 22 June 2021, dropped "for free").
 */
public class Card210_034o extends Card210_034 {
    public Card210_034o() {
        super();
        setGameText("May add 1 alien pilot and 6 passengers. Permanent pilot provides ability of 2. When deployed, you may [download] an alien leader aboard for free. Immune to attrition < 5.");
        setTextState(new TextState("210_34", "Printed",
                "PC card image, 7 January 2019 (Virtual Set 10, 8 January 2019)",
                LocalDate.of(2019, 1, 7), LocalDate.of(2021, 6, 22)));
    }

    @Override
    protected boolean deploysLeaderForFree() {
        return true;
    }
}
