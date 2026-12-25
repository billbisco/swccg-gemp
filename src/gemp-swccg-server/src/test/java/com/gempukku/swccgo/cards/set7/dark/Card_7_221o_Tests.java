package com.gempukku.swccgo.cards.set7.dark;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** The printed text of Bantha Herd: every test of the current card runs on it. */
public class Card_7_221o_Tests extends Card_7_221_Tests {
    @Override
    protected String CardId() {
        return "7_221o";
    }

    @Test
    public void BanthaHerdPrintedHasItsOwnGameText() {
        var card = GetScenario().GetDSCard("herd").getBlueprint();
        assertEquals("Printed", card.getTextState().label());
        assertEquals("7_221", card.getTextState().currentId());
        assertEquals("Deploy on an exterior Tatooine site. Specify starting direction. During your control phase, moves to next adjacent exterior site (reversing direction as necessary). During battle, if your Tusken Raider or bantha here, may add one battle destiny.", card.getGameText());
    }
}
