package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: Chief Bast
 * Text state: d (Decipher's errata, Decipher Glossary Version 2.0, November 1998; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Chief Bast (Decipher Errata 1998)]].
 * He may evacuate from a battle wherever he is aboard a starship, also at a sector or a docking bay site (the current text: at
 * a system).
 * Superseded by the Players Committee "Decipher Errata" sheet (PDF made on 16 April 2013).
 */
public class Card1_165d extends Card1_165 {
    public Card1_165d() {
        super();
        setGameText("Adds 2 to power of anything he pilots. Power +1 if at same site as Tarkin. If a battle was just initiated where Bast is aboard a starship, he may 'evacuate' (relocate) with one other non-droid character present to a related site.");
        setTextState(new TextState("1_165", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected Filter getEvacuationBattleFilter(PhysicalCard self) {
        return Filters.sameLocation(self);
    }
}
