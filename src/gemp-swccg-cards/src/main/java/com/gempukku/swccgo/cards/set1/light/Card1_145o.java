package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Red 3 as printed (Premiere): no Nav Computer icon.
 */
public class Card1_145o extends Card1_145 {
    public Card1_145o() {
        super();
        setGameText("May add 1 pilot and 1 astromech. Must have pilot aboard to use power, maneuver or hyperspeed.");
        removeIcon(Icon.NAV_COMPUTER);
        setTextState(new TextState("1_145", "Printed",
                "Premiere printing (Decipher, December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2017, 5, 31)));
    }
}
