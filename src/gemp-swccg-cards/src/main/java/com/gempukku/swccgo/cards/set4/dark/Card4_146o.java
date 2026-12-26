package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Res Luk Ra'auf
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed "any bounty hunter" defending a battle alone adds one battle destiny, opponent's too. The current
 * card (Card4_146) says "your bounty hunter".
 * Superseded by the Players Committee rules post 1365161 (11 January 2022).
 */
public class Card4_146o extends Card4_146 {
    public Card4_146o() {
        super();
        setGameText("If any bounty hunter is defending a battle alone, add one battle destiny. OR If Bossk, Greedo or Boba Fett is defending a battle alone, add two battle destiny.");
        setTextState(new TextState("4_146", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(2022, 1, 11)));
    }

    @Override
    protected Filter getBountyHunterFilter(PhysicalCard self) {
        return Filters.bounty_hunter;
    }
}
