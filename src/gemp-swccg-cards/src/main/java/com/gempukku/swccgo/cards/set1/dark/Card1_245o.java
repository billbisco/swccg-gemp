package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: Evacuate?
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Evacuate?]] and its image (Premiere-D-evacuate-decipher-archive.gif); superseded by the Players Committee errata (upper bound: Advanced Rulebook 2023 Appendix A, 30 July 2023).
 * As printed, it saves all characters (of either player) aboard any capital starship (of either player). Weapons and devices they carry move with them. If characters of the other player are aboard, only a site can take everyone.
 * Otherwise this state plays as the bare card (Card1_245).
 */
public class Card1_245o extends Card1_245 {
    public Card1_245o() {
        super();
        setGameText("Unless Tarkin is aboard, save all characters, weapons and devices aboard any just-lost capital starship. Relocate them to any one planet site or to one of your capital starships.");
        setTextState(new TextState("1_245", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2023, 7, 30)));
    }

    @Override
    protected Filter getLostStarshipFilter(PhysicalCard self) {
        return Filters.capital_starship;
    }

    @Override
    protected Filter getSavedCharactersOwnerFilter(PhysicalCard self) {
        return Filters.any;
    }
}
