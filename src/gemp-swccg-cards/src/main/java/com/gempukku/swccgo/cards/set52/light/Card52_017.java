package com.gempukku.swccgo.cards.set52.light;

import com.gempukku.swccgo.cards.set2.light.Card2_017;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Revised A New Hope
 * Title: Rebel Commander
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * The Revised reprint adds to the forfeit of your own Rebels only; the black-border card (Card2_017) says
 * "Other Rebels", whoever owns them.
 */
public class Card52_017 extends Card2_017 {
    public Card52_017() {
        super();
        setGameText("Adds 1 to forfeit of each of your other Rebels (except leaders) at same site. Bothan spies deploy free to same location.");
        setTextState(new TextState("2_17", "Revised",
                "Revised A New Hope reprint (Decipher, September 1998)",
                LocalDate.of(1998, 9, 1), null));
    }

    @Override
    protected Filter getRebels(PhysicalCard self) {
        return Filters.and(Filters.your(self), super.getRebels(self));
    }
}
