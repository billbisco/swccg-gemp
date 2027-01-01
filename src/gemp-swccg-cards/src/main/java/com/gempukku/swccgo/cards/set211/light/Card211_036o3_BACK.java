package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 11
 * Type: Objective
 * Title: The Galaxy May Need A Legend / We Need Luke Skywalker
 * Text state: o3 (PC-E3, 11 December 2022; docs/legacy-versions.md "Text states")
 * <p>
 * The 7 side of 211_36o3. Same words as the current back.
 */
public class Card211_036o3_BACK extends Card211_036_BACK {
    public Card211_036o3_BACK() {
        super();
        setGameText("Immediately place Luke out of play (ignore [Death Star II] objective restrictions, if any). For remainder of battle, weapons may not be fired. While this side up, opponent's immunity to attrition is limited to < 6. Once during your turn, may peek at the top card of your Force Pile and Reserve Deck; place both cards (in any order) on top of one of those piles. Where you have two unique (•) Resistance characters, your Force drains are +1 and, once per turn during battle, may cancel an opponent's just drawn destiny to cause a redraw.");
        setTextState(new TextState("211_36_BACK", "PC-E3",
                "PC card image, 11 December 2022",
                LocalDate.of(2022, 12, 11), LocalDate.of(2026, 3, 9)));
    }
}
