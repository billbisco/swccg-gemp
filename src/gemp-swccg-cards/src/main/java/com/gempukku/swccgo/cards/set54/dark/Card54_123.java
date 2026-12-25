package com.gempukku.swccgo.cards.set54.dark;

import com.gempukku.swccgo.cards.set4.dark.Card4_123o;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Revised Dagobah
 * Title: He Is Not Ready
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * The Revised reprint deploys on opponent's character, where the printed card (Card4_123o) and the current card
 * (Card4_123) say any character. It was printed without the dot (non-unique), as the first printing was.
 */
public class Card54_123 extends Card4_123o {
    public Card54_123() {
        super();
        setGameText("Deploy on opponent's character. Subtracts 2 from that character's training destiny draws. OR Deploy on an opponent's pilot at a site. During each of opponent's move phases, opponent must choose to move that character, lose that character or lose 1 Force.");
        setTextState(new TextState("4_123", "Revised",
                "Revised Dagobah reprint (Decipher, December 1999)",
                LocalDate.of(1999, 12, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected Filter getCharacterFilter(PhysicalCard self) {
        return Filters.and(Filters.opponents(self), Filters.character);
    }
}
