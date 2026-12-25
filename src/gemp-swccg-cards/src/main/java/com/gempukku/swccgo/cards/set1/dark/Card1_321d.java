package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: Luke Seeker
 * Text state: d (Decipher's errata; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Luke Seeker (Decipher Errata 2002)]] and its image (Premiere-D-lukeseeker-Decipher-Errata-2002-glossary.png); superseded by the current text (date unknown; upper bound: Advanced Rulebook 2023, 30 July 2023).
 * Decipher's 2002 text keeps the printed movement (during your control phase) and "at same location", and lets the seeker find Luke of ability &lt; 4.
 * Otherwise this state plays as the bare card (Card1_321).
 */
public class Card1_321d extends Card1_321 {
    public Card1_321d() {
        super();
        setGameText("Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase, like a character, at normal use of the Force. When at same location as Luke of ability < 4 or pilot of ability <3, choose one to be immediately lost. Seeker also lost.");
        setTextState(new TextState("1_321", "D-E1", "Decipher Glossary Supplement (29 January 2002)",
                LocalDate.of(2002, 1, 29), LocalDate.of(2023, 7, 30)));
    }

    @Override
    protected Filter getTargetProximityFilter(PhysicalCard self) {
        return Filters.and(Filters.not(self), Filters.atSameLocation(self));
    }

    @Override
    protected boolean movesDuringYourControlPhase() {
        return true;
    }
}
