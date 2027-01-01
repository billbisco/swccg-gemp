package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Leia Seeker
 * Text state: d (Decipher's errata, Decipher Glossary Version 2.0, November 1998; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Leia Seeker (Decipher Errata 1998)]].
 * As printed it finds Leia whatever her ability ("Leia or a warrior of ability < 3") and moves during your control phase, but the
 * character must be present with it (as printed: at same location).
 */
public class Card2_160d extends Card2_160o {
    public Card2_160d() {
        super();
        setGameText("Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase, like a character, at normal use of the Force. When present with Leia or a warrior of ability < 3, choose one to be lost. Seeker also lost.");
        setTextState(new TextState("2_160", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected Filter getTargetProximityFilter(PhysicalCard self) {
        return Filters.presentWith(self);
    }
}
