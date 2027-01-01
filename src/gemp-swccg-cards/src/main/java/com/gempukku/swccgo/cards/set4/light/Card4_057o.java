package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Moving To Attack Position
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed the battle must be at a system. The current card (Card4_057) adds sectors.
 */
public class Card4_057o extends Card4_057 {
    public Card4_057o() {
        super();
        setGameText("Target one starfighter participating in a battle at a system. For remainder of turn, starfighter may not move, is immune to attrition and, if piloted by any Corellian, is power +2.");
        setTextState(new TextState("4_57", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(2017, 5, 31)));
    }

    @Override
    protected Filter getLocationTypeFilter() {
        return Filters.system;
    }
}
