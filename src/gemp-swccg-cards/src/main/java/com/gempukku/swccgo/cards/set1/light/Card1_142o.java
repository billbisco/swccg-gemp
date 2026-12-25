package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Gold 5 as first printed (Premiere Limited, December 1995): no Nav Computer icon, and the sentence about needing a pilot is
 * not on the card yet (Premiere Unlimited added it: Card51_142).
 */
public class Card1_142o extends Card1_142 {
    public Card1_142o() {
        super();
        setGameText("May add 2 pilots or passengers, and 1 astromech.");
        removeIcon(Icon.NAV_COMPUTER);
        setTextState(new TextState("1_142", "Printed",
                "Premiere Limited (Decipher, December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1996, 4, 1)));
    }
}
