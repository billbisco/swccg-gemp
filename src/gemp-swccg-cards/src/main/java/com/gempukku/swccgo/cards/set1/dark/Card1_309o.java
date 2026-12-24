package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.MayNotMoveToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Premiere
 * Title: Sandcrawler
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Sandcrawler (Dark)]] and its image (Premiere-D-sandcrawlerdark-decipher-archive.gif); superseded by the Players Committee errata (upper bound: Advanced Rulebook 2023 Appendix A, 30 July 2023).
 * As printed, it may move only to planet sites, so not to a site that is neither mobile nor on a planet (e.g. a Cloud City site); the errata only forbids mobile sites. "May carry 8 passengers" is the current 1 driver and 7 passengers.
 * Otherwise this state plays as the bare card (Card1_309).
 */
public class Card1_309o extends Card1_309 {
    public Card1_309o() {
        super();
        setGameText("May carry 8 passengers. Must deploy at a Tatooine site. May relocate only to planet sites. Each Jawa at same exterior site is forfeit +1.");
        setTextState(new TextState("1_309", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2023, 7, 30)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiersEvenIfUnpiloted(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotMoveToLocationModifier(self, Filters.and(Filters.site, Filters.not(Filters.planet_site))));
        return modifiers;
    }
}
