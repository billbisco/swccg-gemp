package com.gempukku.swccgo.cards.set702.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Title: Firepower (V)
 * Text state: o (Virtual Set 0 (Players Committee, 24 September 2014); docs/legacy-versions.md "Text states")
 * <p>
 * Also counts a move that only passes through the location.
 */
public class Card702_200096o extends Card702_200096 {
    public Card702_200096o() {
        super();
        setGameText("Plays on table. If opponent moves from a location you occupy during your turn, they lose 2 Force. At end of opponent's turn, if you control two battlegrounds (a site and system) and opponent deployed a card with ability and did not initiate a battle, may retrieve 1 Force.");
        setTextState(new TextState("702_200096", "Printed",
                "Virtual Set 0 (Players Committee, 24 September 2014)",
                LocalDate.of(2014, 9, 24), LocalDate.of(2017, 3, 12)));
    }

    @Override
    protected boolean countsMovingThrough() {
        return true;
    }
}
