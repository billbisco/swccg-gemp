package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 11
 * Type: Objective
 * Title: The Galaxy May Need A Legend / We Need Luke Skywalker
 * Text state: o1 (PC-E1, 15 October 2020; docs/legacy-versions.md "Text states")
 * <p>
 * PC-E1: the errata is on the 7 side only (Card211_036o1_BACK); this side plays as printed.
 */
public class Card211_036o1 extends Card211_036o {
    public Card211_036o1() {
        super();
        setGameText("Deploy Ahch-To system and any [Episode VII] battleground. For remainder of game, you may not Force drain on Ahch-To. You may not deploy [Episode I] locations or non-[Episode VII] Luke. Once per game, may take any one card into hand from Force Pile; reshuffle. Luke deploys only to Ahch-To. While this side up, once per turn, may use 1 Force to [download] an Ahch-To location or [Episode VII] battleground. May flip this card if Luke on Ahch-To and a battle was just initiated involving a Resistance character.");
        setTextState(new TextState("211_36", "PC-E1",
                "Players Committee \"Errata Sheet 2020 October\", official text as of 15 October 2020; the card image is of 14 October 2020 (7 side)",
                LocalDate.of(2020, 10, 15), LocalDate.of(2021, 3, 18)));
    }
}
