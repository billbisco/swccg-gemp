package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.conditions.Condition;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Rebel Flight Suit
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed it works only with starfighters, while the character is aboard one (as a passenger too), and the
 * pilot "adds at least 2 to maneuver". Decipher Glossary 2.0 (November 1998, Card4_014d) changed it to piloting
 * any starfighter, combat vehicle or shuttle vehicle. "Any pilot" is your own pilot, as for every device.
 */
public class Card4_014o extends Card4_014d {
    public Card4_014o() {
        super();
        setGameText("Deploy on any pilot. While aboard any starfighter, that character is considered to be the 'matching pilot' (pilot adds at least 2 to maneuver and draws one battle destiny if not able to otherwise).");
        setTextState(new TextState("4_14", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getMatchingFilter() {
        return Filters.starfighter;
    }

    @Override
    protected Condition getMatchingPilotCondition(PhysicalCard self) {
        return new OnTableCondition(self, Filters.and(Filters.samePermanentCardId(self.getAttachedTo()), Filters.aboard(getMatchingFilter())));
    }
}
