package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Han's Toolkit, Decipher's 2002 errata: Effects of any kind, those immune to Alter or Control too.
 * The text shows Decipher's published typo ("one of you characters").
 */
public class Card4_010d extends Card4_010 {
    public Card4_010d() {
        super();
        setGameText("Use 1 force to deploy on one of you characters, vehicles or starships (free on Falcon or Han). While aboard a vehicle or starship, you may use 1 force to cancel any Interrupt or Effect of any kind which targets that vehicle or starship.");
        setTextState(new TextState("4_10", "D-E1",
                "Decipher Glossary Supplement (29 January 2002)",
                LocalDate.of(2002, 1, 29), LocalDate.of(2017, 5, 31)));
    }

    @Override
    protected Filter getExceptedFilter() {
        return Filters.none;
    }
}
