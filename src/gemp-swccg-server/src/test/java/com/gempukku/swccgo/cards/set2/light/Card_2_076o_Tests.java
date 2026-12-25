package com.gempukku.swccgo.cards.set2.light;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** The printed text of Rogue Bantha: every test of the current card runs on it. */
public class Card_2_076o_Tests extends Card_2_076_Tests {
    @Override
    protected String CardId() {
        return "2_76o";
    }

    @Test
    public void RogueBanthaPrintedHasItsOwnGameText() {
        var card = GetScenario().GetLSCard("bantha").getBlueprint();
        assertEquals("Printed", card.getTextState().label());
        assertEquals("2_76", card.getTextState().currentId());
        assertEquals("May carry 2 passengers. Bantha ability = ½. May move as a ‘react.’ At start of battle at same exterior site, one Tusken Raider present (your choice) is ‘trampled’ (immediately lost).", card.getGameText());
    }
}
