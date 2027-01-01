package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Coruscant
 * Type: Objective
 * Title: The Hyperdrive Generator's Gone / We'll Need A New One
 * Text state: o (as printed, 8 August 2001; docs/legacy-versions.md "Text states")
 * <p>
 * Printed 0 side from wiki.swccg.com [[The Hyperdrive Generator's Gone / We'll Need A New One]] (Decipher archive
 * scan), the same words as the current card (Card12_089): this state plays as the current card. The errata is on the
 * 7 side: see Card12_089o_BACK.
 * Superseded by the Players Committee Advanced Rulebook 1.7.1, Appendix A (6 July 2007; the errata can be older).
 */
public class Card12_089o extends Card12_089 {
    public Card12_089o() {
        super();
        setTextState(new TextState("12_89", "Printed", "Coruscant printing (Decipher, 8 August 2001)",
                LocalDate.of(2001, 8, 8), LocalDate.of(2007, 7, 6)));
    }
}
