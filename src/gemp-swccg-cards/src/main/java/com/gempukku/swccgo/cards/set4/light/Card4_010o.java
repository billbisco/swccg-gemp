package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Han's Toolkit
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed it cancels only an "Interrupt or Effect". The later texts say "Effect of any kind" (the current card,
 * Card4_010), which adds Immediate, Utinni, Mobile and other kinds of Effects.
 */
public class Card4_010o extends Card4_010 {
    public Card4_010o() {
        super();
        setGameText("Use 1 Force to deploy on one of your characters, vehicles or starships (free on Millennium Falcon or Han). While aboard a vehicle or starship, you may use 1 Force to cancel any Interrupt or Effect which targets that vehicle or starship.");
        setTextState(new TextState("4_10", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected Filter getExceptedFilter() {
        return Filters.none;
    }

    @Override
    protected Filter getEffectFilter() {
        return Filters.Effect;
    }

    @Override
    protected String getEffectDescription() {
        return "Effect";
    }
}
