package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Title: Chief Bast
 * Text state: d (Decipher Glossary Version 2.0 (November 1998); docs/legacy-versions.md "Text states")
 * <p>
 * Works in a battle at a sector too, and the other character may belong to either player (the text does not say "your").
 */
public class Card1_165d extends Card1_165 {
    public Card1_165d() {
        super();
        setGameText("Adds 2 to power of anything he pilots. Power +1 if at same site as Tarkin. If a battle was just initiated where Bast is aboard a starship, he may 'evacuate' (relocate) with one other non-droid character present to a related site.");
        setTextState(new TextState("1_165", "D-E1",
                "Decipher Glossary Version 2.0 (November 1998)",
                LocalDate.of(1998, 11, 1), LocalDate.of(2017, 5, 31)));
    }

    @Override
    protected Filter getBattleLocationFilter(PhysicalCard self) {
        return Filters.sameSystemOrSector(self);
    }

    @Override
    protected Filter getOtherCharacterFilter(PhysicalCard self) {
        return Filters.non_droid_character;
    }
}
