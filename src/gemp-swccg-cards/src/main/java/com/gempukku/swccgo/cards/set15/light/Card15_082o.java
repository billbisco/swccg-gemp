package com.gempukku.swccgo.cards.set15.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.TitleComponent;
import com.gempukku.swccgo.common.Uniqueness;

import java.time.LocalDate;

/**
 * Set: Reflections Gold
 * Text state: o (the original 2001 playtest card; docs/legacy-versions.md "Text states")
 * <p>
 * Neither title is printed with a uniqueness dot, so the card is unrestricted; both titles of the bare card are unique.
 * Source: the scan RG-C1-Gift-Of-The-Mentor-Skywalkers.jpg on wiki.swccg.com.
 */
public class Card15_082o extends Card15_082 {
    public Card15_082o() {
        setUniqueness(Uniqueness.UNRESTRICTED);
        setTextState(new TextState("15_82", "Printed",
                "Reflections Gold playtest card (Decipher, December 2001; the set was never released)",
                LocalDate.of(2001, 12, 12), LocalDate.of(2021, 9, 9)));
    }

    @Override
    public Uniqueness getPrintedComponentUniqueness(TitleComponent component) {
        return Uniqueness.UNRESTRICTED;
    }
}
