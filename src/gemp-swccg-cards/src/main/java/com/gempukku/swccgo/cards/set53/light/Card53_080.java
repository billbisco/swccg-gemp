package com.gempukku.swccgo.cards.set53.light;

import com.gempukku.swccgo.cards.set3.light.Card3_080;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Revised Hoth
 * Title: Surface Defense Cannon
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * The Revised reprint targets a character or creature "present"; the current card (Card3_080) targets one "at same
 * site", so also a character aboard a vehicle or starship there. The printed card (Card3_080o) compares a
 * character to ability and targets no creature.
 */
public class Card53_080 extends Card3_080 {
    public Card53_080() {
        super();
        setGameText("Use 1 Force to deploy on your starfighter, free on Falcon. May target a character or creature present using 1 Force. Draw destiny. Target hit if destiny +1 > defense value.");
        setTextState(new TextState("3_80", "Revised",
                "Revised Hoth reprint (Decipher, October 1998)",
                LocalDate.of(1998, 10, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getTargetRangeFilter(PhysicalCard self) {
        return Filters.present(self);
    }
}
