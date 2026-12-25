package com.gempukku.swccgo.cards.set52.dark;

import com.gempukku.swccgo.cards.set2.dark.Card2_091;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Revised A New Hope
 * Title: Imperial Commander
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * The Revised reprint adds to the forfeit of your own Imperials only; the black-border card (Card2_091) says
 * "Other Imperials", whoever owns them.
 */
public class Card52_091 extends Card2_091 {
    public Card52_091() {
        super();
        setGameText("Adds 1 to forfeit of each of your other Imperials (except leaders) at same site.");
        setTextState(new TextState("2_91", "Revised",
                "Revised A New Hope reprint (Decipher, September 1998)",
                LocalDate.of(1998, 9, 1), null));
    }

    @Override
    protected Filter getImperials(PhysicalCard self) {
        return Filters.and(Filters.your(self), super.getImperials(self));
    }
}
