package com.gempukku.swccgo.cards.set702.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Title: Strategic Reserves (V)
 * Text state: o (Virtual Set 4 (Players Committee, 29 June 2016); docs/legacy-versions.md "Text states")
 * <p>
 * A unique First Order stormtrooper may be placed here too.
 */
public class Card702_204048o extends Card702_204048 {
    public Card702_204048o() {
        super();
        setGameText("Deploy on table. Once per turn, may cancel a Force drain by placing here from hand a First Order stormtrooper. Your cards here may deploy as if from hand (if Effect canceled by opponent, any characters here may immediately deploy for free).");
        setTextState(new TextState("702_204048", "Printed",
                "Virtual Set 4 (Players Committee, 29 June 2016)",
                LocalDate.of(2016, 6, 29), LocalDate.of(2018, 7, 9)));
    }

    @Override
    protected Filter getStormtrooperFilter() {
        return Filters.and(Filters.First_Order_character, Filters.stormtrooper);
    }
}
