package com.gempukku.swccgo.cards.set1107.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Title: Slave I (V)
 * Text state: o (Original Virtual Set 7 slip (16 July 2004); docs/legacy-versions.md "Text states")
 * <p>
 * The pilot must be unique and may be any bounty hunter.
 */
public class Card1107_019o extends Card1107_019 {
    public Card1107_019o() {
        super();
        setGameText("May add 1 unique (•) alien (or bounty hunter) pilot and 3 passengers. May deploy with Boba Fett of destiny < 3 for free as a 'react'. Maneuver +2, power may not be reduced, and immune to attrition < 5 if Fett piloting. [Ship-docking]");
        setTextState(new TextState("1107_19", "Printed",
                "Original Virtual Set 7 slip (16 July 2004)",
                LocalDate.of(2004, 7, 16), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected Filter getGameTextValidPilotFilter(String playerId, SwccgGame game, PhysicalCard self) {
        return Filters.and(Filters.unique, Filters.or(Filters.alien, Filters.bounty_hunter));
    }
}
