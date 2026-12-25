package com.gempukku.swccgo.cards.set52.dark;

import com.gempukku.swccgo.cards.set2.dark.Card2_160o;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Revised A New Hope
 * Title: Leia Seeker
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * The Revised reprint, between the printed card (Card2_160o) and the current card (Card2_160): it moves during
 * your control phase as printed, but makes a character lost only when present with it, as on the current card. Any
 * Leia may be chosen, whatever her ability, as printed.
 */
public class Card52_160 extends Card2_160o {
    public Card52_160() {
        super();
        setGameText("Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase, like a character, at normal use of the Force. When present with Leia or a warrior of ability < 3, choose one to be lost. Seeker also lost.");
        setTextState(new TextState("2_160", "Revised",
                "Revised A New Hope reprint (Decipher, September 1998)",
                LocalDate.of(1998, 9, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected Filter getTargetProximityFilter(PhysicalCard self) {
        return Filters.presentWith(self);
    }
}
