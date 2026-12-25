package com.gempukku.swccgo.cards.set112.dark;

import com.gempukku.swccgo.cards.PrintedRep;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import java.time.LocalDate;

/**
 * Set: Premium (Jabba's Palace Sealed Deck)
 * Type: Objective
 * Title: My Kind Of Scum / Fearless And Inventive
 * Text state: o (as printed, 25 October 2000; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the card scan, swccg.com/wiki [[My Kind Of Scum / Fearless And Inventive]]; superseded by the Players Committee errata of
 * 15 October 2024, which takes any alien "with a defined species". As printed the Rep's lore specifies its species (PrintedRep).
 * The 7 side has the same words on both.
 */
public class Card112_015o extends Card112_015 {
    public Card112_015o() {
        super();
        setGameText("Deploy Desert Heart and a Jabba's Palace site. May deploy Well Guarded. Reveal one unique (•) alien from your deck whose lore specifies its species. This card is your Rep. For remainder of game, your Rep is a leader. Well Guarded is immune to Alter. You may not deploy 'insert' cards or operatives. While frozen Han on table, Rebels are immune to No Bargain and Bad Feeling Have I. Flip this card if you occupy two battleground sites (must occupy a third with a non-unique alien of your Rep's species if a non-Tatooine location is on table).");
        setTextState(new TextState("112_15", "Printed",
                "Jabba's Palace Sealed Deck printing (Decipher, October 2000)",
                LocalDate.of(2000, 10, 25), LocalDate.of(2024, 10, 15)));
    }

    @Override
    protected Filter getRepFilter() {
        return Filters.and(super.getRepFilter(), PrintedRep.speciesSpecified);
    }
}
