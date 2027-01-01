package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Crash Landing
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed the AT-AT need only be "at a site", and the target is any "non-creature vehicle at" the same or an
 * adjacent exterior site: either player's, present or not. Decipher Glossary 2.0 (November 1998) added "present"
 * twice and "opponent's" (the current card, Card3_120).
 */
public class Card3_120o extends Card3_120 {
    public Card3_120o() {
        super();
        setGameText("If you have a piloted AT-AT at a site, target a non-creature vehicle at same or adjacent exterior site. Draw destiny. If that AT-AT has a vehicle weapon, add 1 to destiny draw. Target 'crashes' if total destiny > 3.");
        setTextState(new TextState("3_120", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getAtAtLocationFilter() {
        return Filters.at(Filters.site);
    }

    @Override
    protected Filter getVehicleFilter(PhysicalCard self, Filter siteFilter) {
        return Filters.at(siteFilter);
    }
}
