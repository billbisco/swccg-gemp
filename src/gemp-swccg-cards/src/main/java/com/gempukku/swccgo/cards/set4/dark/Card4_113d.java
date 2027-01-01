package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Vine Snake
 * Text state: d (Decipher errata; docs/legacy-versions.md "Text states")
 * <p>
 * Decipher Glossary Supplement (29 January 2002): it attaches to any character, droids included. The Players
 * Committee changed it to a non-droid character (the current card, Card4_113).
 */
public class Card4_113d extends Card4_113 {
    public Card4_113d() {
        super();
        setGameText("Habitat: planet sites (except Hoth). Attacks a character by attaching. X starts at 0. Every move phase, draw destiny; each time destiny > ability, add 1 to X. Character is power -X (eaten if power = 0).");
        setTextState(new TextState("4_113", "D-E1",
                "Decipher Glossary Supplement, 29 January 2002",
                LocalDate.of(2002, 1, 29), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected Filter getHostFilter() {
        return Filters.character;
    }
}
