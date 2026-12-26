package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Endor
 * Title: Corporal Janse
 * Text state: o (as printed, 30 June 1999; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[Corporal Janse]] (Decipher archive scan); the current text is [[Corporal Janse
 * (PC Errata)]]. The printed "When Janse fires" and the PC errata "If Janse just targeted" happen at the same point
 * of a GEMP weapon firing (targeting), so this state reuses the current card's game text code. Superseded by the
 * Players Committee rules post 1399329 (1 February 2023).
 */
public class Card8_006o extends Card8_006 {
    public Card8_006o() {
        super();
        setGameText("When firing a character weapon, adds 1 to each weapon destiny draw. When Janse fires an A280 Sharpshooter Rifle at a character at an adjacent site and is using Sorry About The Mess, it is a Used Interrupt.");
        setTextState(new TextState("8_6", "Printed",
                "Endor printing (Decipher, 30 June 1999)",
                LocalDate.of(1999, 6, 30), LocalDate.of(2023, 2, 1)));
    }
}
