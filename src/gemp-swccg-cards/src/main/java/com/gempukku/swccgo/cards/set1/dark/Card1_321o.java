package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: Luke Seeker
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Luke Seeker]] and its image (Premiere-D-lukeseeker-decipher-archive.gif); superseded by Decipher's Glossary Supplement errata (29 January 2002).
 * As printed, the seeker moves during your control phase (not like an undercover spy) and finds its targets at the same location, not only present (so also aboard an enclosed vehicle). The ability limit applies to both characters named, which is how Decipher read it: its 2002 errata for Luke Seeker had to raise the limit for Luke.
 * Otherwise this state plays as the bare card (Card1_321).
 */
public class Card1_321o extends Card1_321 {
    public Card1_321o() {
        super();
        setGameText("Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase, like a character, at normal use of the Force. When at same location as Luke or pilot of ability < 3, choose one to be immediately lost. Seeker also lost.");
        setTextState(new TextState("1_321", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected Filter getEligibleSeekerTargetFilter(SwccgGame game, PhysicalCard self) {
        return Filters.and(Filters.or(Filters.Luke, Filters.pilot), Filters.abilityLessThan(3));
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
