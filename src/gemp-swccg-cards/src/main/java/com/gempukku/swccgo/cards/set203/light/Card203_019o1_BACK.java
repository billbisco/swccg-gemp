package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 3
 * Text state: 203_19o1_BACK (docs/legacy-versions.md "Text states")
 * <p>
 * A Weakness Can Be Found with the errata of 27 July 2016, which added Alderaan: same words as the current card.
 */
public class Card203_019o1_BACK extends Card203_019_BACK {
    public Card203_019o1_BACK() {
        super();
        setTextState(new TextState("203_19_BACK", "PC-E1",
                "Players Committee Rules Team, Appendix A addition, 27 July 2016 (7 side only)",
                LocalDate.of(2016, 7, 27), LocalDate.of(2017, 9, 25)));
    }
}
