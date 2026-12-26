package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Endor
 * Title: Firefight
 * Text state: o (as printed, 30 June 1999; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[Firefight]] (Decipher archive scan); the current text is [[Firefight (PC
 * Errata)]]. The PC errata reworded the card without changing how GEMP plays it, so this state reuses the current
 * card's game text code and differs only in its text and text-state information. Superseded by the Players Committee
 * rules post 879652 (2 May 2014).
 */
public class Card8_050o extends Card8_050 {
    public Card8_050o() {
        super();
        setGameText("During a battle, if you have weapons at both sites adjacent to that battle, add 3 to your total power and add one battle destiny. OR For remainder of turn, your scout at an exterior site is power +1 and adds 1 to each of that character's weapon destiny draws.");
        setTextState(new TextState("8_50", "Printed",
                "Endor printing (Decipher, 30 June 1999)",
                LocalDate.of(1999, 6, 30), LocalDate.of(2014, 5, 2)));
    }
}
