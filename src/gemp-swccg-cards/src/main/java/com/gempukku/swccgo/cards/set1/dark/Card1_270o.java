package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: Tallon Roll
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Tallon Roll]] and its image (Premiere-D-tallonroll-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed, your starfighter may be any Imperial starfighter (the errata says a TIE/ln), and both must be at a system (sectors came later).
 * Otherwise this state plays as the bare card (Card1_270).
 */
public class Card1_270o extends Card1_270 {
    public Card1_270o() {
        super();
        setGameText("Target two starfighter's at same system (one Rebel, one Imperial). Each player draws destiny. Opponent totals destiny and starship's power. You total destiny, starship's power and starship's maneuver. Lowest total immediately loses starfighter.");
        setTextState(new TextState("1_270", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getLocationFilter() {
        return Filters.system;
    }

    @Override
    protected Filter getYourStarfighterFilter() {
        return Filters.and(Filters.Imperial_starship, Filters.at(Filters.system));
    }
}
