package com.gempukku.swccgo.cards.set15.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.TitleComponent;
import com.gempukku.swccgo.common.Uniqueness;

import java.time.LocalDate;

/**
 * Set: Reflections Gold
 * Text state: o (the original 2001 playtest card; docs/legacy-versions.md "Text states")
 * <p>
 * Only I Know is printed with a uniqueness dot; both titles of the bare card are unique. The 'react' clause is printed
 * "by deploy there" (a misprint).
 * Source: the scan RG-C1-Were-You-Looking-For-Me-I-Know.jpg on wiki.swccg.com.
 */
public class Card15_150o extends Card15_150 {
    public Card15_150o() {
        setGameText("USED: Take one or two communications or protocol droids (or one of each) into hand from Reserve Deck; reshuffle. LOST: Retrieve C-3PO. OR If C-3PO is in battle at a site, add one battle destiny (or two if with three Ewoks). OR If Leia and Han are in a battle together, add two battle destiny. OR If opponent just initiated a battle against Han, you may 'react' by deploy there (for free) Leia and/or her matching weapon from hand and/or Reserve Deck; reshuffle.");
        setTextState(new TextState("15_150", "Printed",
                "Reflections Gold playtest card (Decipher, December 2001; the set was never released)",
                LocalDate.of(2001, 12, 12), LocalDate.of(2021, 9, 9)));
    }

    @Override
    public Uniqueness getPrintedComponentUniqueness(TitleComponent component) {
        return component.name().equals("I Know") ? Uniqueness.UNIQUE : Uniqueness.UNRESTRICTED;
    }
}
