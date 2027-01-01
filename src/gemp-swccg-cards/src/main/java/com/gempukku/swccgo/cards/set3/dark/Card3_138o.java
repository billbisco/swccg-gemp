package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Trample
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed it targets either player's character, 'crashed' vehicle or unpiloted vehicle with maneuver at the
 * same exterior site as your AT-AT or AT-ST; neither has to be present. Decipher's errata changed it to opponent's
 * cards present where your AT-AT or AT-ST is present, at any site, and "with maneuver" to "without armor" (the
 * current card, Card3_138).
 */
public class Card3_138o extends Card3_138 {
    public Card3_138o() {
        super();
        setGameText("Target a character, 'crashed' vehicle or unpiloted vehicle with maneuver at same exterior site as one of your piloted AT-ATs or AT-STs. Draw destiny. Character lost if destiny > ability. Vehicle lost if destiny < 7.");
        setTextState(new TextState("3_138", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getUnpilotedVehicleFilter() {
        return Filters.hasManeuverDefined;
    }

    @Override
    protected Filter getTargetFilter(PhysicalCard self, Filter trampler) {
        return Filters.at(Filters.and(Filters.exterior_site, Filters.sameSiteAs(self, trampler)));
    }
}
