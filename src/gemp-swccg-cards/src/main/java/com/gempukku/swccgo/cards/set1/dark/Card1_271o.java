package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: The Circle Is Now Complete
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[The Circle Is Now Complete]] and its image (Premiere-D-thecircleisnowcomplete-decipher-archive.gif); superseded by Decipher's Glossary Supplement errata (29 January 2002).
 * As printed, Vader and Obi-Wan only have to be at the same site, so either may be aboard a vehicle there; the errata says present.
 * Otherwise this state plays as the bare card (Card1_271).
 */
public class Card1_271o extends Card1_271 {
    public Card1_271o() {
        super();
        setGameText("If Vader and Obi-Wan are at same site, use 1 Force to initiate a duel between them. Either Jedi is power +2 if they have a lightsaber. Loser of battle is out of play, and he (the same persona) may not be deployed for the remainder of game.");
        setTextState(new TextState("1_271", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected Filter getTogetherAtSiteFilter(PhysicalCard self, Filter otherFilter) {
        return Filters.and(Filters.at(Filters.site), Filters.with(self, otherFilter));
    }

    @Override
    protected Filter getTogetherWithFilter(PhysicalCard other) {
        return Filters.with(other);
    }
}
