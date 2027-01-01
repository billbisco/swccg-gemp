package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Rogue 2
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Rogue 2]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed it adds 2 to any search party destiny of yours while it is piloted (the errata: only if all pilots aboard are
 * part of that search party).
 */
public class Card3_067o extends Card3_067 {
    public Card3_067o() {
        super();
        setGameText("May add 2 pilots or passengers. Immune to attrition < 3 if Zev piloting. If piloted, may add 2 to search party destiny draws.");
        setTextState(new TextState("3_67", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected boolean mayAddToSearchPartyDestiny(SwccgGame game, PhysicalCard self) {
        return Filters.piloted.accepts(game, self);
    }
}
