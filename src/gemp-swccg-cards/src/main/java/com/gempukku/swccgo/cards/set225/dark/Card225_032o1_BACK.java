package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 25
 * Type: Objective
 * Title: The First Order Reigns / The Resistance Is Doomed
 * Text state: o1 (Players Committee errata E1; the back plays as the current back)
 */
public class Card225_032o1_BACK extends Card225_032_BACK {
    public Card225_032o1_BACK() {
        setTextState(new TextState("225_32_BACK", "PC-E1",
                "Players Committee errata (E1), 9 March 2026",
                LocalDate.of(2026, 3, 9), LocalDate.of(2026, 5, 10)));
    }
}
