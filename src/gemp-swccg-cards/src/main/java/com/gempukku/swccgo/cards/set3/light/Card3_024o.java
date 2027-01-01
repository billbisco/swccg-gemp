package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: WED-1016 'Techie' Droid
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[WED-1016 'Techie' Droid]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed it does not cover related cloud sectors (added by the errata).
 */
public class Card3_024o extends Card3_024 {
    public Card3_024o() {
        super();
        setGameText("While at an exterior planet site or docking bay, once per turn may lose 1 Force to cause a 'hit' starship or vehicle at same or adjacent site or related system to go to your Used Pile rather than your Lost Pile.");
        setTextState(new TextState("3_24", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected boolean savesOnlyWhenForfeited() {
        return false;
    }

    @Override
    protected Filter getRelatedPlaceFilter(PhysicalCard self) {
        return Filters.relatedSystem(self);
    }
}
