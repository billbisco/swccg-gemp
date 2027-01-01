package com.gempukku.swccgo.cards.set54.dark;

import com.gempukku.swccgo.cards.set4.dark.Card4_172;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Revised Dagobah
 * Title: TIE Avenger
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * The Revised reprint deploys for 1 less "to same location as your Imperial capital starship": at a sector too,
 * but only with your own. The current card (Card4_172) says "to same system as any Imperial capital starship".
 */
public class Card54_172 extends Card4_172 {
    public Card54_172() {
        super();
        setGameText("Deploys -1 to same location as your Imperial capital starship. May add 1 pilot. Boosted TIE Cannon may deploy aboard.");
        setTextState(new TextState("4_172", "Revised",
                "Revised Dagobah reprint (Decipher, December 1999)",
                LocalDate.of(1999, 12, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected Filter getReducedDeployCostLocationFilter(PhysicalCard self) {
        return Filters.sameLocationAs(self, Filters.and(Filters.your(self), Filters.Imperial_starship, Filters.capital_starship));
    }
}
