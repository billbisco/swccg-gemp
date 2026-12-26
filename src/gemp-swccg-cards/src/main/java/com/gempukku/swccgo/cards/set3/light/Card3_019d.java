package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Shawn Valdez
 * Text state: d (Decipher's errata, Decipher Glossary Version 2.0, November 1998; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Shawn Valdez (Decipher Errata 1998)]].
 * It plays as printed (3_19o), but not as the current card: the move is not the troopers' regular move.
 * Superseded by the Players Committee "Decipher Errata" sheet (PDF made on 16 April 2013).
 */
public class Card3_019d extends Card3_019o {
    public Card3_019d() {
        super();
        setGameText("Whenever you just initiated a battle at same site as Shawn, your troopers at adjacent sites who have not already battled this turn may immediately move to same site.");
        setTextState(new TextState("3_19", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2013, 4, 16)));
    }
}
