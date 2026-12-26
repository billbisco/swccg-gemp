package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Cloud City
 * Title: Gambler's Luck
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, the first function counts "any gambler" defending a battle alone, so it also adds your battle destiny when
 * an opponent's lone gambler is defending. (The second function was already limited to your Lando.)
 * Superseded by the Players Committee rules post 1365161 (11 January 2022).
 */
public class Card5_048o extends Card5_048 {
    public Card5_048o() {
        super();
        setGameText("If any gambler is defending a battle alone at a site, add one battle destiny (draw two destiny and choose one). OR If your Lando is defending a battle alone at a site, add two battle destiny (draw three destiny and choose two).");
        setTextState(new TextState("5_48", "Printed",
                "Cloud City printing (Decipher, November 1997)",
                LocalDate.of(1997, 11, 1), LocalDate.of(2022, 1, 11)));
    }

    @Override
    protected Filter getGamblerFilter(PhysicalCard self) {
        // As printed: any gambler, not only yours
        return Filters.gambler;
    }
}
