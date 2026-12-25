package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Double Agent
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Double Agent]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed the Tonnika Sisters cross over wherever they are at a site, also aboard a vehicle or starship (the errata:
 * "present at a site"). "Lost if destiny > 0" when Undercover is the errata's "add 2 ... > 2".
 */
public class Card2_048o extends Card2_048 {
    public Card2_048o() {
        super();
        setGameText("If both players have a spy at the same site, draw destiny. Opponent's spy is lost if destiny > 2. If spy is Undercover, it is lost if destiny > 0. OR Tonnika Sisters cross to your side. Use as your own.");
        setTextState(new TextState("2_48", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getTonnikaSistersPlaceFilter() {
        return Filters.at(Filters.site);
    }
}
