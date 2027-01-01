package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Conquest
 * Text state: o (as printed, 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[Conquest]] (Decipher archive scan); superseded by the Players Committee errata, wiki [[Conquest (PC Errata)]].
 * The printed wording plays the same as the current text in GEMP, so this state reuses the bare card's game text
 * code (Card2_152) and differs only in its game text and text-state information.
 * The errata: Players Committee Advanced Rulebook 1.7.1, Appendix A (6 July 2007; the errata can be older).
 */
public class Card2_152o extends Card2_152 {
    public Card2_152o() {
        super();
        setGameText("May add 6 pilots, 8 passengers, 2 vehicles and 4 TIEs. Has ship-docking capability. Permanent pilot aboard provides ability of 1. After initiating battle against Falcon, may look at Rebel hand.");
        setTextState(new TextState("2_152", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(2007, 7, 6)));
    }
}
