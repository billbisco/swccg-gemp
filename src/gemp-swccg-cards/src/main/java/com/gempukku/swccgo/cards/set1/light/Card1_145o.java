package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Red 3 as first printed (Premiere Limited, December 1995): no Nav Computer icon, and the sentence about needing a pilot is
 * not on the card yet (Premiere Unlimited added it: Card51_145).
 */
public class Card1_145o extends Card1_145 {
    public Card1_145o() {
        super();
        setGameText("May add 1 pilot and 1 astromech.");
        removeIcon(Icon.NAV_COMPUTER);
        setTextState(new TextState("1_145", "Printed",
                "Premiere Limited (Decipher, December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1996, 4, 1)));
    }
}
