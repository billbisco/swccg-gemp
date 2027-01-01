package com.gempukku.swccgo.cards.set7.light;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** The printed text of Commander Wedge Antilles: every test of the current card runs on it. */
public class Card_7_012o_Tests extends Card_7_012_Tests {
    @Override
    protected String CardId() {
        return "7_12o";
    }

    @Test
    public void CommanderWedgeAntillesPrintedHasItsOwnGameText() {
        var card = GetScenario().GetLSCard("wedge").getBlueprint();
        assertEquals("Printed", card.getTextState().label());
        assertEquals("7_12", card.getTextState().currentId());
        assertEquals("Adds 3 to power of anything he pilots. When piloting Rogue 3, also adds 2 to maneuver and draws one battle destiny if not able to otherwise. May use 2 Force to take one One More Pass into hand from Reserve Deck; reshuffle.", card.getGameText());
    }
}
