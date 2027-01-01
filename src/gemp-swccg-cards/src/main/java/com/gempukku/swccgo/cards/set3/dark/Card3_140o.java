package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Walker Barrage
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed the AT-AT need only be "at a site", interior or exterior, and it targets either player's artillery
 * weapon. Decipher Glossary 2.0 (November 1998) added "present" and "opponent's" (the current card, Card3_140).
 */
public class Card3_140o extends Card3_140 {
    public Card3_140o() {
        super();
        setGameText("If you have a piloted AT-AT at a site, target an artillery weapon at same or adjacent exterior site. Draw destiny. Target lost if destiny +1 > forfeit. Also, one opponent's character at same site as target (random selection) lost if destiny +1 > 6.");
        setTextState(new TextState("3_140", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getAtAtLocationFilter(PhysicalCard self, Filter artilleryWeapon) {
        return Filters.at(Filters.sameOrAdjacentSiteAs(self, Filters.and(artilleryWeapon, Filters.at(Filters.exterior_site))));
    }

    @Override
    protected Filter getArtilleryWeaponFilter(PhysicalCard self) {
        return Filters.artillery_weapon;
    }
}
