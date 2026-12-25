package com.gempukku.swccgo.cards.set51.light;

import com.gempukku.swccgo.cards.set1.light.Card1_142o;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Gold 5, white border (Premiere Unlimited, April 1996): the first printing (Card1_142o) with the sentence about needing a pilot.
 * The rules say the same of every starship, so both play alike.
 */
public class Card51_142 extends Card1_142o {
    public Card51_142() {
        super();
        setGameText("May add 2 pilots or passengers, and 1 astromech. Must have pilot aboard to use power, maneuver or hyperspeed.");
        setTextState(new TextState("1_142", "Unlimited",
                "Premiere Unlimited, white border (Decipher, April 1996)",
                LocalDate.of(1996, 4, 1), LocalDate.of(2017, 5, 31)));
    }
}
