package com.gempukku.swccgo.cards.set702.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Title: Thrown Back (V)
 * Text state: o (Virtual Set 3 (Players Committee, 4 December 2015); docs/legacy-versions.md "Text states")
 * <p>
 * Your own protocol droid does not stop the once-per-turn action.
 */
public class Card702_203016o extends Card702_203016 {
    public Card702_203016o() {
        super();
        setGameText("Deploy on table. While no card stacked here, may stack opponent's just-played Interrupt here. Opponent may use 3 Force to place an Interrupt here in Used Pile. Once per turn, may place a card from hand on bottom of Used Pile. [Immune to Alter]");
        setTextState(new TextState("702_203016", "Printed",
                "Virtual Set 3 (Players Committee, 4 December 2015)",
                LocalDate.of(2015, 12, 4), LocalDate.of(2022, 7, 1)));
    }

    @Override
    protected boolean mayPlaceCardFromHand(SwccgGame game, PhysicalCard self) {
        return true;
    }
}
