package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: Escape Pod
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Escape Pod]] and its image (Premiere-L-escapepod-decipher-archive.gif); superseded by the Players Committee errata (upper bound: Advanced Rulebook 2023 Appendix A, 30 July 2023).
 * As printed, it saves all characters (of either player) aboard any capital starship (of either player). Weapons and devices they carry move with them.
 * Otherwise this state plays as the bare card (Card1_079).
 */
public class Card1_079o extends Card1_079 {
    public Card1_079o() {
        super();
        setGameText("Save all characters, weapons, and devices aboard any just-lost capital starship. Relocate them to any planet site.");
        setTextState(new TextState("1_79", "Printed", "Premiere (December 1995)",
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
