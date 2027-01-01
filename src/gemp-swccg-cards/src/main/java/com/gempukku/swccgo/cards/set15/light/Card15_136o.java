package com.gempukku.swccgo.cards.set15.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Reflections Gold
 * Text state: o (the original 2001 playtest card; docs/legacy-versions.md "Text states")
 * <p>
 * Strike Blocked is printed with one credit; the remastered card has three.
 * Source: the scan RG-C1-Strike-Blocked.jpg on wiki.swccg.com.
 */
public class Card15_136o extends Card15_136 {
    public Card15_136o() {
        setCredits(1);
        setTextState(new TextState("15_136", "Printed",
                "Reflections Gold playtest card (Decipher, December 2001; the set was never released)",
                LocalDate.of(2001, 12, 12), LocalDate.of(2021, 9, 9)));
    }
}
