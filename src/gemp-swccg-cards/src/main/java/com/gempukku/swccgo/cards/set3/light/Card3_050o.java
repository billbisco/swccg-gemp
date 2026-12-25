package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Under Attack
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Under Attack]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed the vehicle and your warrior need only be at the same site, so your warrior may be aboard a vehicle (the errata:
 * "present with").
 */
public class Card3_050o extends Card3_050 {
    public Card3_050o() {
        super();
        setGameText("During your control phase, target a vehicle with armor at same site as one of your warriors. Draw destiny. If warrior has a Concussion Grenade or a lightsaber, add 3 to destiny draw (7 if both). Vehicle (and grenade) lost if total destiny > armor.");
        setTextState(new TextState("3_50", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getVehicleTargetRangeFilter(PhysicalCard self) {
        return Filters.at(Filters.sameSiteAs(self, Filters.and(Filters.your(self), Filters.warrior)));
    }

    @Override
    protected Filter getWarriorRangeFilter(PhysicalCard vehicle) {
        return Filters.atSameSite(vehicle);
    }
}
