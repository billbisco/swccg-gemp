package com.gempukku.swccgo.cards.set15.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Reflections Gold
 * Text state: o (the original 2001 playtest card; docs/legacy-versions.md "Text states")
 * <p>
 * Corellian Retort & Fly Casual is printed "USED INTERRUPT" although its game text has USED: and LOST: functions, so every
 * function is played as a Used Interrupt. The bare card is a Used Or Lost Interrupt.
 * Source: the scan RG-C1-Corellian-Retort-Fly-Casual.jpg on wiki.swccg.com.
 */
public class Card15_072o extends Card15_072 {
    public Card15_072o() {
        setCardSubtype(CardSubtype.USED);
        setTextState(new TextState("15_72", "Printed",
                "Reflections Gold playtest card (Decipher, December 2001; the set was never released)",
                LocalDate.of(2001, 12, 12), LocalDate.of(2021, 9, 9)));
    }
}
