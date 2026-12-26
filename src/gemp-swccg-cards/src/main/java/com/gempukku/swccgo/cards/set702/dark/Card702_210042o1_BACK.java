package com.gempukku.swccgo.cards.set702.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Virtual Modern blanked
 * Type: Objective
 * Former PC id: 210_42 until 15 July 2023
 * Title: Ralltiir Operations / In The Hands Of The Empire (V)
 * Text state: o1 (PC-E1, 8 December 2019; docs/legacy-versions.md "Text states")
 * <p>
 * The 7 side of 702_210042o1. Same words as the current back.
 * Superseded by the Players Committee errata sheet (12 December 2022).
 */
public class Card702_210042o1_BACK extends Card702_210042_BACK {
    public Card702_210042o1_BACK() {
        super();
        setTextState(new TextState("702_210042_BACK", "PC-E1",
                "Players Committee \"December 2019 Errata\" sheet, 8 December 2019, effective immediately; the card image is of 11 January 2021",
                LocalDate.of(2019, 12, 8), LocalDate.of(2022, 12, 12)));
    }
}
