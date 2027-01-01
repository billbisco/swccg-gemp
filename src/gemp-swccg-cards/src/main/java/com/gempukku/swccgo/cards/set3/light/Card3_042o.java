package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Fall Back!
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Fall Back!]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed all your characters there move, also those aboard a vehicle or starship at the site (the current text:
 * "present in battle").
 */
public class Card3_042o extends Card3_042 {
    public Card3_042o() {
        super();
        setGameText("If opponent just initiated a battle at an exterior site with more than double your total power, use 1 Force to cancel the battle and move all your characters there to an adjacent site where the opponent has no presence.");
        setTextState(new TextState("3_42", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getCharactersThereFilter(SwccgGame game) {
        return Filters.at(Filters.battleLocation);
    }
}
