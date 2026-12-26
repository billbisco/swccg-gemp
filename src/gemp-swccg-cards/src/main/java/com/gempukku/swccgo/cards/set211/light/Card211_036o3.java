package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 11
 * Type: Objective
 * Title: The Galaxy May Need A Legend / We Need Luke Skywalker
 * Text state: o3 (PC-E3, 11 December 2022; docs/legacy-versions.md "Text states")
 * <p>
 * PC-E3: the errata is on the 7 side only (Card211_036o3_BACK); this side plays as PC-E2 (Card211_036o2).
 */
public class Card211_036o3 extends Card211_036o2 {
    public Card211_036o3() {
        super();
        setGameText("Deploy Ahch-To system and any [Episode VII] battleground. For remainder of game, Luke deploys only to Ahch-To. You may not Force drain on Ahch-To. You may not deploy [Episode I] locations or non-[Episode VII] Luke. You may not deploy Jedi while a Jedi on table. Once per game, may take any one card into hand from Force Pile; reshuffle. While this side up, once per turn, may use 1 Force to [download] an Ahch-To location or [Episode VII] battleground. May flip this card if Luke on Ahch-To and a battle was just initiated involving a Resistance character.");
        setTextState(new TextState("211_36", "PC-E3",
                "PC card image, 11 December 2022",
                LocalDate.of(2022, 12, 11), LocalDate.of(2026, 3, 9)));
    }
}
