package com.gempukku.swccgo.cards.set220.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Title: Thrown Back (V)
 * Text state: o (Virtual Defensive Shields (Players Committee, December 2022); docs/legacy-versions.md "Text states")
 * <p>
 * Costs 2 Force and protects 2 cards.
 */
public class Card220_010o extends Card220_010 {
    public Card220_010o() {
        super();
        setGameText("Plays on table. At end of a turn, if opponent has 15 or more cards in hand, may use 2 Force to shuffle all but 9 (random selection) into Used Pile. If Monnok or Drop! just targeted your hand, may reveal 2 cards from hand; they cannot be removed or checked for duplicates.");
        setTextState(new TextState("220_10", "Printed",
                "Virtual Defensive Shields (Players Committee, December 2022)",
                LocalDate.of(2022, 12, 12), LocalDate.of(2024, 7, 22)));
    }

    @Override
    protected int getNumber() {
        return 2;
    }
}
