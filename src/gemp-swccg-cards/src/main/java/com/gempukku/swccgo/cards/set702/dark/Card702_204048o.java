package com.gempukku.swccgo.cards.set702.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: Virtual Modern blanked
 * Type: Effect
 * Title: Strategic Reserves (V) (Virtual Set 4)
 * Text state: o (PC card image of 8 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * Any First Order stormtrooper may be placed here, unique ones too; the E-marked image of 9 July 2018 (Card702_204048)
 * added "non-unique". The PC image archive starts on 8 July 2018, so the text may be older.
 */
public class Card702_204048o extends Card702_204048 {
    public Card702_204048o() {
        super();
        setGameText("Deploy on table. Once per turn, may cancel a Force drain by placing here from hand a First Order stormtrooper. Your cards here may deploy as if from hand (if Effect canceled by opponent, any characters here may immediately deploy for free).");
        setTextState(new TextState("702_204048", "Printed",
                "PC card image, 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2018, 7, 8), LocalDate.of(2018, 7, 9)));
    }

    @Override
    protected Filter getStormtrooperFilter() {
        return Filters.and(Icon.FIRST_ORDER, Filters.stormtrooper);
    }
}
