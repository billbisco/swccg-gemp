package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 3
 * Text state: 203_19o2_BACK (docs/legacy-versions.md "Text states")
 * <p>
 * A Weakness Can Be Found: same words as the current card.
 */
public class Card203_019o2_BACK extends Card203_019_BACK {
    public Card203_019o2_BACK() {
        super();
        setTextState(new TextState("203_19_BACK", "PC-E2",
                "Players Committee Rules Team, Appendix A, 25 September 2017; PC card images uploaded by 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2017, 9, 25), LocalDate.of(2024, 12, 30)));
    }
}
