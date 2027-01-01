package com.gempukku.swccgo.cards.set212.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set 12: Slip Sliding Away (V)
 * Text state: o1 (PC-E1) (docs/legacy-versions.md "Text states")
 */
public class Card212_004o1 extends Card212_004o {
    public Card212_004o1() {
        super();
        setGameText("If you have deployed a site with exactly two [Dark Side] (and no other locations), deploy a battleground site. Then, unless you have deployed Imperial Square or a site with \"Palace\" in title, deploy up to three Effects that are always immune to Alter. Place Interrupt in Lost Pile.");
        setTextState(new TextState("212_4", "PC-E1",
                "Players Committee \"Errata Sheet 2020 October\", official text as of 15 October 2020; the card image is of 14 October 2020",
                LocalDate.of(2020, 10, 15), LocalDate.of(2022, 4, 21)));
    }

    @Override
    protected Filter noEffectsSite() {
        return Filters.or(Filters.Coruscant_Imperial_Square, super.noEffectsSite());
    }

    @Override
    protected int minimumEffects() {
        return 1;
    }
}
