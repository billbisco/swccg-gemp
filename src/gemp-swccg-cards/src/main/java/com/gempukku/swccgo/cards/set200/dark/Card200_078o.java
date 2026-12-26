package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Set 0
 * Type: Character
 * Title: Darth Vader (V)
 * Text state: o, as first published (docs/legacy-versions.md "Text states")
 * <p>
 * Twice if with "a" Black Squadron pilot: an opponent's (Black Squadron of the Resistance) counts too.
 */
public class Card200_078o extends Card200_078 {
    public Card200_078o() {
        super();
        setGameText("[Pilot] 3. While aboard a starship, it is immune to attrition < 5. During battle at same system (twice if with a Black Squadron pilot), may cumulatively subtract 2 from a just drawn destiny. Immune to attrition < 5.");
        setTextState(new TextState("200_78", "Printed",
                "Players Committee release sheet Set-0.pdf, Internet Archive capture of 6 August 2016",
                LocalDate.of(2016, 8, 6), LocalDate.of(2017, 7, 4)));
    }

    @Override
    protected Filter blackSquadronPilot(PhysicalCard self) {
        return Filters.Black_Squadron_pilot;
    }
}
