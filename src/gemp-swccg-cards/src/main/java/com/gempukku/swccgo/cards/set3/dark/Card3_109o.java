package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Responsibility Of Command
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed opponent may not initiate a battle or Force drain "where target is present". Decipher Glossary 2.0
 * (November 1998) changed it to "at same location as target" (the current card, Card3_109), so only as printed
 * does a target aboard a vehicle or starship not stop them.
 */
public class Card3_109o extends Card3_109 {
    public Card3_109o() {
        super();
        setGameText("Use 2 Force to deploy on any war room at a Rebel Base. Target a Rebel with forfeit > 4 or an opponent's leader. Opponent may not initiate a battle or a Force drain where target is present. Utinni Effect canceled when reached by target.");
        setTextState(new TextState("3_109", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getTargetsLocationFilter(PhysicalCard target) {
        return Filters.wherePresent(target);
    }
}
