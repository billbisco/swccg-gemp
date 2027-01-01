package com.gempukku.swccgo.cards.set205.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 5
 * Text state: 205_14o_BACK (docs/legacy-versions.md "Text states")
 * <p>
 * Luke Skywalker, The Emperor's Prize (back) as first published: may not be placed in Reserve Deck for remainder of game.
 */
public class Card205_014o_BACK extends Card205_014_BACK {
    public Card205_014o_BACK() {
        setGameText("Immediately 'thaw' Luke (Luke is a non-frozen captive escorted by Vader). While this side up, subtracts 3 from attempts to cross Luke over (even while a captive). Place out of play if released or about to leave table.");
        setMayNotBePlacedInReserveDeck(true);
        setTextState(new TextState("205_14_BACK", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 5 released 23 November 2016",
                LocalDate.of(2016, 11, 23), LocalDate.of(2023, 8, 16)));
    }
}
