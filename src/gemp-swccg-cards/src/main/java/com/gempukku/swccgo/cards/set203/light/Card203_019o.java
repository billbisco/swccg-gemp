package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 3
 * Text state: 203_19o (docs/legacy-versions.md "Text states")
 * <p>
 * Diplomatic Mission To Alderaan as first published: this side plays as in 2016 (203_19o1); the other side downloads only a
 * Tatooine battleground site.
 */
public class Card203_019o extends Card203_019o1 {
    public Card203_019o() {
        super();
        setTextState(new TextState("203_19", "Printed",
                "Virtual Set 3, by 7 December 2015 (Set 3 design blog); Virtual Card Slips Master List, 6 August 2016",
                LocalDate.of(2015, 12, 7), LocalDate.of(2016, 7, 27)));
    }
}
