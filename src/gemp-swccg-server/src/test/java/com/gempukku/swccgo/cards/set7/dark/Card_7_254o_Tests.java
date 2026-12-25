package com.gempukku.swccgo.cards.set7.dark;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** The printed text of In Range: every test of the current card runs on it. */
public class Card_7_254o_Tests extends Card_7_254_Tests {
    @Override
    protected String CardId() {
        return "7_254o";
    }

    @Test
    public void InRangePrintedHasItsOwnGameText() {
        var card = GetScenario().GetDSCard("inRange").getBlueprint();
        assertEquals("Printed", card.getTextState().label());
        assertEquals("7_254", card.getTextState().currentId());
        assertEquals("If you have a Star Destroyer in a battle, during the weapons segment use its tractor beam for free. Add 2 to tractor beam destiny if targeting a unique (•) starship. If not captured, target is power and maneuver -3 for remainder of battle.", card.getGameText());
    }
}
