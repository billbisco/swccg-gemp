package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Captain Needa
 * Text state: d (Decipher errata; docs/legacy-versions.md "Text states")
 * <p>
 * Decipher Glossary 2.0 (November 1998): "If in a battle where you choose to forfeit characters, you must forfeit
 * Needa first", so none of your other characters in that battle, not even a 'hit' one, may be forfeited before
 * him. The Players Committee let 'hit' characters be forfeited (the current card, Card4_093).
 */
public class Card4_093d extends Card4_093 {
    public Card4_093d() {
        super();
        setGameText("Adds 2 to power of anything he pilots. When piloting Avenger, that starship is also immune to attrition < 4. You may re-target applicable Utinni Effects to Needa. If in a battle where you choose to forfeit characters, you must forfeit Needa first.");
        setTextState(new TextState("4_93", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2022, 12, 23)));
    }

    @Override
    protected Filter getMayNotBeForfeitedFilter() {
        return Filters.any;
    }
}
