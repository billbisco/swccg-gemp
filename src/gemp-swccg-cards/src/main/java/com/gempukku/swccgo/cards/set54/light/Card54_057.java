package com.gempukku.swccgo.cards.set54.light;

import com.gempukku.swccgo.cards.set4.light.Card4_057;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Revised Dagobah
 * Title: Moving To Attack Position
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * The Revised reprint targets only your own starfighter, at a system or sector. The printed card (Card4_057o) and
 * the current card (Card4_057) target either player's starfighter.
 */
public class Card54_057 extends Card4_057 {
    public Card54_057() {
        super();
        setGameText("Target your starfighter participating in a battle at a system or sector. For remainder of turn, starfighter may not move, is immune to attrition and, if piloted by a Corellian, is power +2.");
        setTextState(new TextState("4_57", "Revised",
                "Revised Dagobah reprint (Decipher, December 1999)",
                LocalDate.of(1999, 12, 1), LocalDate.of(2017, 5, 31)));
    }

    @Override
    protected Filter getStarfighterFilter(PhysicalCard self) {
        return Filters.and(Filters.your(self), Filters.starfighter);
    }
}
