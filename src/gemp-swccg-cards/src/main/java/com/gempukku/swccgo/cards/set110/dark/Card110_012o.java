package com.gempukku.swccgo.cards.set110.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Premium (Enhanced Jabba's Palace)
 * Title: Zuckuss In Mist Hunter
 * Text state: o (as printed, 12 January 2000; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[Zuckuss In Mist Hunter]] (Decipher archive scan); the current text is [[Zuckuss
 * In Mist Hunter (PC Errata)]] (Players Committee errata, Advanced Rulebook 2023 Appendix A). The PC errata reworded
 * the card without changing how GEMP plays it, so this state reuses the current card's game text code and differs
 * only in its text and text-state information. Superseded by the Players Committee Advanced Rulebook 2.0, Appendix A
 * (27 August 2012; not in version 1.7.1 of 2007).
 */
public class Card110_012o extends Card110_012 {
    public Card110_012o() {
        super();
        setGameText("May add 1 pilot and 3 passengers. Permanent pilot is •Zuckuss, who provides ability of 4 and adds 2 to power. Unless opponent has total ability > 6 piloting here, opponent's total battle destiny here = zero.");
        setTextState(new TextState("110_12", "Printed",
                "Enhanced Jabba's Palace printing (Decipher, 12 January 2000)",
                LocalDate.of(2000, 1, 12), LocalDate.of(2012, 8, 27)));
    }
}
