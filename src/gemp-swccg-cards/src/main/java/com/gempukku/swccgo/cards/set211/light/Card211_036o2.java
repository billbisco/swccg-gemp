package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 11
 * Type: Objective
 * Title: The Galaxy May Need A Legend / We Need Luke Skywalker
 * Text state: o2 (PC-E2, 18 March 2021; docs/legacy-versions.md "Text states")
 * <p>
 * PC-E2: as printed (Card211_036o), and you may not deploy Jedi while a Jedi on table.
 */
public class Card211_036o2 extends Card211_036o {
    public Card211_036o2() {
        super();
        setGameText("Deploy Ahch-To system and any [Episode VII] battleground. For remainder of game, Luke deploys only to Ahch-To. You may not Force drain on Ahch-To. You may not deploy [Episode I] locations or non-[Episode VII] Luke. You may not deploy Jedi while a Jedi on table. Once per game, may take any one card into hand from Force Pile; reshuffle. While this side up, once per turn, may use 1 Force to [download] an Ahch-To location or [Episode VII] battleground. May flip this card if Luke on Ahch-To and a battle was just initiated involving a Resistance character.");
        setTextState(new TextState("211_36", "PC-E2",
                "PC card image, 18 March 2021",
                LocalDate.of(2021, 3, 18), LocalDate.of(2022, 12, 11)));
    }

    @Override
    protected boolean mayNotDeployJediWhileJediOnTable() {
        return true;
    }
}
