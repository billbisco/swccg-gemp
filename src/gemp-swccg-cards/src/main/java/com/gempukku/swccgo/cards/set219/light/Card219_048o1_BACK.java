package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 19
 * Type: Objective
 * Title: Zero Hour / Liberation Of Lothal
 * Text state: o1 (Players Committee errata E1; the back plays as the current back)
 */
public class Card219_048o1_BACK extends Card219_048_BACK {
    public Card219_048o1_BACK() {
        setTextState(new TextState("219_48_BACK", "PC-E1",
                "Players Committee errata (E1), 18 September 2022",
                LocalDate.of(2022, 9, 18), LocalDate.of(2024, 12, 29)));
    }
}
