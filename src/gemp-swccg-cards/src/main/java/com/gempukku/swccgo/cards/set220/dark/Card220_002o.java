package com.gempukku.swccgo.cards.set220.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Title: Drop! (V)
 * Text state: o (Virtual Defensive Shields (Players Committee, December 2022); docs/legacy-versions.md "Text states")
 * <p>
 * Costs 2 Force and protects 2 cards.
 */
public class Card220_002o extends Card220_002 {
    public Card220_002o() {
        super();
        setGameText("Plays on table. At end of a turn, if opponent has 15 or more cards in hand, may use 2 Force to shuffle all but 9 (random selection) into Used Pile. If Grimtaash or Thrown Back just targeted your hand, may reveal 2 cards from hand; they cannot be removed or checked for duplicates.");
        setTextState(new TextState("220_2", "Printed",
                "Virtual Defensive Shields (Players Committee, December 2022)",
                LocalDate.of(2022, 12, 12), LocalDate.of(2024, 7, 22)));
    }

    @Override
    protected int getNumber() {
        return 2;
    }
}
