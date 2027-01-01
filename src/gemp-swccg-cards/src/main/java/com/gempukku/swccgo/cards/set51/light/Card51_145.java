package com.gempukku.swccgo.cards.set51.light;

import com.gempukku.swccgo.cards.set1.light.Card1_145o;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Red 3, white border (Premiere Unlimited, April 1996): the first printing (Card1_145o) with the sentence about needing a pilot.
 * The rules say the same of every starship, so both play alike.
 */
public class Card51_145 extends Card1_145o {
    public Card51_145() {
        super();
        setGameText("May add 1 pilot and 1 astromech. Must have pilot aboard to use power, maneuver or hyperspeed.");
        setTextState(new TextState("1_145", "Unlimited",
                "Premiere Unlimited, white border (Decipher, April 1996)",
                LocalDate.of(1996, 4, 1), LocalDate.of(2017, 5, 31)));
    }
}
