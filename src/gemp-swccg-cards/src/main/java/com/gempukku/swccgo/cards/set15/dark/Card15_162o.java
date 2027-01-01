package com.gempukku.swccgo.cards.set15.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Reflections Gold
 * Text state: o (the original 2001 playtest card; docs/legacy-versions.md "Text states")
 * <p>
 * The title is printed "Governer Tarkin" (a misprint); it is the same card as Governor Tarkin for every rule.
 * Source: the scan RG-C1-Governer-Tarkin.jpg on wiki.swccg.com.
 */
public class Card15_162o extends Card15_162 {
    public Card15_162o() {
        setDisplayTitle("Governer Tarkin");
        setTextState(new TextState("15_162", "Printed",
                "Reflections Gold playtest card (Decipher, December 2001; the set was never released)",
                LocalDate.of(2001, 12, 12), LocalDate.of(2021, 9, 9)));
    }
}
