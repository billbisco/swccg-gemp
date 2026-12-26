package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Eject! Eject!
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Eject! Eject!]] and its image (ANH-L-ejecteject-decipher-archive.gif); superseded by
 * the Players Committee Rules Supplement (27 January 2003), which refers to the errata of its counterpart Come With
 * Me. As printed, the starfighter "may now add 1 pilot", also when it had two permanent pilots; the errata adds one
 * pilot for each permanent pilot removed. Otherwise this state plays as the bare card (Card2_032).
 * The Glossary of November 1998 reworded the card, still with one pilot: it plays as this state.
 */
public class Card2_032o extends Card2_032 {
    public Card2_032o() {
        super();
        setGameText("Use 1 Force to attempt to eliminate a starfighter's permanent pilot. Draw destiny. If destiny > 2, deploy on starfighter to remove permanent pilot. May now add 1 pilot. Must have pilot aboard to use power, maneuver or hyperspeed. (Immune to Alter.)");
        setTextState(new TextState("2_32", "Printed", "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(2003, 1, 27)));
    }

    @Override
    protected float getPilotCapacityAdded(float permanentPilotsRemoved) {
        return 1;
    }
}
