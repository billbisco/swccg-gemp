package com.gempukku.swccgo.cards.set112.light;

import com.gempukku.swccgo.cards.PrintedRep;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import java.time.LocalDate;

/**
 * Set: Premium (Jabba's Palace Sealed Deck)
 * Type: Objective
 * Title: Agents In The Court / No Love For The Empire
 * Text state: o (as printed, 25 October 2000; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the card scan, swccg.com/wiki [[Agents In The Court / No Love For The Empire]]; superseded by the Players Committee errata of
 * 12 November 2022, which takes any alien "with a defined species". As printed the Rep's lore specifies its species (PrintedRep).
 * The 7 side has the same words on both.
 */
public class Card112_001o extends Card112_001 {
    public Card112_001o() {
        super();
        setGameText("Deploy Hutt Trade Route and a Jabba's Palace site. May deploy Yarna d'al' Gargan. Reveal one unique (•) alien from your deck whose lore specifies its species. This card is your Rep. For remainder of game, your Rep is a leader. Yarna d'al' Gargan is immune to Alter. You may not deploy 'insert' cards or operatives. While a rancor is at Rancor Pit, Trap Door is immune to Bo Shuda. Flip this card if you occupy two battleground sites (must occupy a third with a non-unique alien of your Rep's species if a non-Tatooine location is on table).");
        setTextState(new TextState("112_1", "Printed",
                "Jabba's Palace Sealed Deck printing (Decipher, October 2000)",
                LocalDate.of(2000, 10, 25), LocalDate.of(2022, 11, 12)));
    }

    @Override
    protected Filter getRepFilter() {
        return Filters.and(super.getRepFilter(), PrintedRep.speciesSpecified);
    }
}
