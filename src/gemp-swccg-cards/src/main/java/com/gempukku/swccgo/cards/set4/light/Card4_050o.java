package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Egregious Pilot Error
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed the capital starships must be at the same system. Decipher Glossary 2.0 (November 1998) added sectors
 * (the current card, Card4_050).
 */
public class Card4_050o extends Card4_050 {
    public Card4_050o() {
        super();
        setGameText("During opponent's control phase, if opponent has two or more capital starships at same system, draw destiny. If destiny -1 < number of opponent's capital starships there, those starships may not move or participate in battle until end of your next turn.");
        setTextState(new TextState("4_50", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getLocationTypeFilter() {
        return Filters.system;
    }
}
