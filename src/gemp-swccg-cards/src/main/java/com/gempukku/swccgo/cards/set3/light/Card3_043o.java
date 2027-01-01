package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: I Thought They Smelled Bad On The Outside
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[I Thought They Smelled Bad On The Outside]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed it protects any "one character at same site", also one aboard a vehicle or an opponent's character (the errata:
 * "present").
 */
public class Card3_043o extends Card3_043 {
    public Card3_043o() {
        super();
        setGameText("Sacrifice (lose) one of your creature vehicles to cause one character at same site to be immune to Exposure, Ice Storm, Frostbite or Gravel Storm this turn. (Two characters are immune if sacrificing a Ronto.) OR Double Tzizvvt's power until he moves.");
        setTextState(new TextState("3_43", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getCreatureVehiclePlaceFilter(PhysicalCard self) {
        return Filters.at(Filters.sameSiteAs(self, Filters.character));
    }

    @Override
    protected Filter getCharacterToProtectFilter(PhysicalCard self, PhysicalCard creatureVehicle) {
        return Filters.and(Filters.character, Filters.atSameSite(creatureVehicle));
    }
}
