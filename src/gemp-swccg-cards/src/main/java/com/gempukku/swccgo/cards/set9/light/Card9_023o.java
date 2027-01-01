package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Death Star II
 * Title: Lieutenant Telsij
 * Text state: o (as printed, 19 July 2000; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[Lieutenant Telsij]] (Decipher archive scan); the current text is [[Lieutenant
 * Telsij (PC Errata)]]. The PC errata reworded the card without changing how GEMP plays it, so this state reuses the
 * current card's game text code and differs only in its text and text-state information. Superseded by the Players
 * Committee rules post 1366279 (25 January 2022).
 */
public class Card9_023o extends Card9_023 {
    public Card9_023o() {
        super();
        setGameText("Adds 2 to power of anything he pilots. When at a system, sector or docking bay, once during each of your deploy phases, may subtract 2 from deploy cost of your unique (•) Y-wing deploying here.");
        setTextState(new TextState("9_23", "Printed",
                "Death Star II printing (Decipher, 19 July 2000)",
                LocalDate.of(2000, 7, 19), LocalDate.of(2022, 1, 25)));
    }
}
