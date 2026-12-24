package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Come With Me
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Come With Me]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed 1 pilot may be added however many permanent pilots are removed (the current text: one for each).
 */
public class Card2_118o extends Card2_118 {
    public Card2_118o() {
        super();
        setGameText("Use 1 Force to attempt to eliminate a starfighter's permanent pilot. Draw destiny. If destiny > 2, deploy on starfighter to remove permanent pilot. May now add 1 pilot. Must have pilot aboard to use power, maneuver or hyperspeed. (Immune to Alter.)");
        setTextState(new TextState("2_118", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected int getNumPilotsToAdd(int numPermanentPilotsRemoved) {
        return 1;
    }
}
