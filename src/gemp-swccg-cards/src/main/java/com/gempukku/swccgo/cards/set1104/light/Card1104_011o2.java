package com.gempukku.swccgo.cards.set1104.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Virtual Set 4: Battle Of Hoth
 * Title: Local Uprising (V) / Liberation (V)
 * Text state: o2 (erratum of 10 June 2003; docs/legacy-versions.md "Text states")
 * <p>
 * The front plays as the first slip (Card1104_011o); the erratum changes the back, Card1104_011o2_BACK.
 */
public class Card1104_011o2 extends Card1104_011o {
    public Card1104_011o2() {
        super();
        setTextState(new TextState("1104_11", "PC-E1",
                "Players Committee erratum of 10 June 2003 (rules supplement, 25 August 2003)",
                LocalDate.of(2003, 6, 10), LocalDate.of(2006, 12, 4)));
    }
}
