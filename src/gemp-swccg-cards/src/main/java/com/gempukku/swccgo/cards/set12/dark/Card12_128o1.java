package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;

import java.time.LocalDate;

/**
 * Set: Coruscant
 * Type: Effect
 * Title: Allegations Of Corruption
 * Text state: o1 (PC-E1, the "E"-marked PC card image of 8 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * This image has the Grabber icon and prints the Defensive Shield's words on the Effect: it is not "Immune to Alter".
 * When the PC replaced it is not established.
 */
public class Card12_128o1 extends Card12_128 {
    public Card12_128o1() {
        super();
        setGameText("Plays on table. Once per game, may use 1 Force to stack one Interrupt just played here. To play any new Interrupt of the same name, player must first stack it here and use +1 Force for each Interrupt in stack, even if Interrupt is normally free.");
        removeImmuneToCardTitle(Title.Alter);
        setTextState(new TextState("12_128", "PC-E1",
                "PC card image marked E, 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2018, 7, 8), null));
    }
}
