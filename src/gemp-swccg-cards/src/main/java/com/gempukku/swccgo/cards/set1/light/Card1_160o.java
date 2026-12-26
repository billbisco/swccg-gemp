package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: Tagge Seeker
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Tagge Seeker]] and its image (Premiere-L-taggeseeker-decipher-archive.gif); superseded
 * by the Players Committee Advanced Rulebook 1.7.1, Appendix A (6 July 2007; the errata can be older). As printed,
 * the seeker moves during your control phase (not like an undercover spy) and finds its targets at the same location,
 * not only present (so also aboard an enclosed vehicle). The ability limit applies to both characters named, which is
 * how Decipher read it: its 2002 errata for Luke Seeker had to raise the limit for Luke. Otherwise this state plays
 * as the bare card (Card1_160).
 */
public class Card1_160o extends Card1_160 {
    public Card1_160o() {
        super();
        setGameText("Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase (like a character) at normal use of the Force. When at same location as Tagge or warrior of ability < 3, choose one to be immediately lost. Seeker also lost.");
        setTextState(new TextState("1_160", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2007, 7, 6)));
    }

    @Override
    protected Filter getTargetProximityFilter(PhysicalCard self) {
        return Filters.and(Filters.not(self), Filters.atSameLocation(self));
    }

    @Override
    protected boolean movesDuringYourControlPhase() {
        return true;
    }

    /** "Tagge or warrior of ability < 3": the limit is the warrior's (Decipher's 1998 Leia Seeker errata: "Leia or a warrior of ability < 3"). */
    @Override
    protected Filter getEligibleSeekerTargetFilter(SwccgGame game, PhysicalCard self) {
        return Filters.or(Filters.Tagge, Filters.and(Filters.warrior, Filters.abilityLessThan(3)));
    }
}
